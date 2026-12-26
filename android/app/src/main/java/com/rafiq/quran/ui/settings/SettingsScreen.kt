package com.rafiq.quran.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafiq.quran.BuildConfig
import com.rafiq.quran.R
import com.rafiq.quran.data.model.AppColorTheme
import com.rafiq.quran.data.model.AppThemeMode
import com.rafiq.quran.data.model.CalculationMethod
import com.rafiq.quran.data.model.IslamicPatternStyle
import com.rafiq.quran.data.model.MushafEdition
import com.rafiq.quran.data.model.QuranFontChoice
import com.rafiq.quran.ui.home.DeveloperDuaaDialog
import com.rafiq.quran.ui.theme.LocalHomePalette
import com.rafiq.quran.ui.theme.LocalMushafTypography
import com.rafiq.quran.ui.theme.fontFamilyForChoice
import com.rafiq.quran.update.AppUpdateChecker
import com.rafiq.quran.update.UpdateCheckResult
import com.rafiq.quran.update.UpdateInfo
import com.rafiq.quran.update.UpdateInstallResult
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    onOpenStorageManagement: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showAboutDetails by remember { mutableStateOf(true) }
    var showDeveloperDialog by remember { mutableStateOf(false) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var isInstallingUpdate by remember { mutableStateOf(false) }
    var updateDownloadProgress by remember { mutableIntStateOf(0) }
    var updateCheckStatus by remember { mutableStateOf<String?>(null) }
    var foundUpdate by remember { mutableStateOf<UpdateInfo?>(null) }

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
                    text = "الإعدادات والتحكم الكامل",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "١٢ خطاً للمصحف، ٧ ثيمات للقراءة، و١٠ ألوان للهوية الإسلامية",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ١. المظهر والألوان والخطوط والنقش
        item {
            val mushafTypography = LocalMushafTypography.current
            val isDarkPalette = LocalHomePalette.current.isDark
            val jalalahColor = if (isDarkPalette) Color(0xFFFB7185) else Color(0xFFE11D48)

            SettingsCard(title = "المظهر والألوان والخطوط والنقش") {
                Text("ثيمات الخلفية والقراءة (${AppThemeMode.entries.size} ثيمات)", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppThemeMode.entries.chunked(3).forEach { rowModes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowModes.forEach { mode ->
                                val isSelected = state.userPrefs.themeMode == mode
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { viewModel.setThemeMode(mode) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(mode.previewHex))
                                                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), CircleShape)
                                            )
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = mode.titleAr,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = mode.subtitleAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            repeat(3 - rowModes.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                Text("ثيمات ألوان التطبيق (${AppColorTheme.entries.size} ألوان)", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppColorTheme.entries.chunked(5).forEach { rowColors ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowColors.forEach { colorOption ->
                                val isSelected = state.userPrefs.colorTheme == colorOption
                                val primaryColor = Color(colorOption.primaryHex)
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) primaryColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) primaryColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { viewModel.setColorTheme(colorOption) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(primaryColor)
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = colorOption.titleAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            repeat(5 - rowColors.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                // القراءة الليلية التلقائية بمستشعر الضوء
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Brightness4,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer { scaleX = -1f }
                    )
                    Text("القراءة الليلية التلقائية (مستشعر الضوء)", style = MaterialTheme.typography.labelLarge)
                }
                SettingSwitchRow(
                    title = "ضبط الثيم والسطوع تلقائياً حسب إضاءة الغرفة",
                    subtitle = if (state.ambientLight.hasSensor) {
                        "قراءة المستشعر الحالية: ${state.ambientLight.lux.roundToInt()} لوكس"
                    } else {
                        "لا يتوفر مستشعر ضوء في هذا الجهاز"
                    },
                    checked = state.userPrefs.autoNightModeEnabled,
                    onCheckedChange = viewModel::setAutoNightModeEnabled
                )
                if (state.userPrefs.autoNightModeEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("عتبة التحول للوضع الليلي", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = "${state.userPrefs.autoNightLuxThreshold.roundToInt()} Lux",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = state.userPrefs.autoNightLuxThreshold,
                        onValueChange = viewModel::setAutoNightLuxThreshold,
                        valueRange = 5f..100f
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                SettingSwitchRow(
                    title = "إظهار النقش والزخرفة الإسلامية في المصحف",
                    subtitle = "إطارات وزخارف هندسية ذهبية حول صفحات القرآن",
                    checked = state.userPrefs.islamicPatternEnabled,
                    onCheckedChange = viewModel::setIslamicPatternEnabled
                )
                if (state.userPrefs.islamicPatternEnabled) {
                    Text("نمط النقش والزخرفة", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IslamicPatternStyle.entries.forEach { pattern ->
                            FilterChip(
                                selected = state.userPrefs.islamicPatternStyle == pattern,
                                onClick = { viewModel.setIslamicPatternStyle(pattern) },
                                label = { Text(pattern.titleAr) }
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("خطوط المصحف الشريف (${QuranFontChoice.entries.size} خطاً)", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = "معاينة مباشرة",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // صندوق المعاينة الحية للخط المختار حالياً
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFD4AF37).copy(alpha = 0.08f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            Color(0xFFC9A243).copy(alpha = 0.45f),
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                append("بِسْمِ ")
                                withStyle(SpanStyle(color = jalalahColor, fontWeight = FontWeight.Bold)) {
                                    append("اللَّهِ")
                                }
                                append(" الرَّحْمَٰنِ الرَّحِيمِ ﴿١﴾ الْحَمْدُ ")
                                withStyle(SpanStyle(color = jalalahColor, fontWeight = FontWeight.Bold)) {
                                    append("لِلَّهِ")
                                }
                                append(" رَبِّ الْعَالَمِينَ ﴿٢﴾")
                            },
                            fontFamily = mushafTypography.fontFamily,
                            fontSize = (20f * state.userPrefs.fontScale).coerceIn(16f, 34f).sp,
                            lineHeight = (34f * state.userPrefs.fontScale).coerceIn(28f, 56f).sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "الخط الحالي: ${state.userPrefs.fontChoice.titleAr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // شبكة الخطوط الـ 12 بحيث يظهر اسم كل خط بنوعه الفعلي
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuranFontChoice.entries.chunked(2).forEach { rowFonts ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowFonts.forEach { font ->
                                val isSelected = state.userPrefs.fontChoice == font
                                val itemFont = remember(font) { fontFamilyForChoice(font) }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { viewModel.setFontChoice(font) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = font.titleAr,
                                                fontFamily = itemFont,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = font.subtitleAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            repeat(2 - rowFonts.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("مقياس حجم الخط", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = "${(state.userPrefs.fontScale * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = state.userPrefs.fontScale,
                    onValueChange = viewModel::setFontScale,
                    valueRange = 0.8f..1.8f
                )
            }
        }

        // ٢. مكتبة المصاحف المعتمدة وإعدادات القراءة
        item {
            SettingsCard(title = "مكتبة المصاحف المعتمدة (${MushafEdition.entries.size} طبعات) والقراءة") {
                Text(
                    text = "اختر طبعة المصحف المناسبة (يُحفظ اختيارك تلقائياً وبشكل دائم)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "المصحف المفعّل الآن: ${state.userPrefs.mushafEdition.titleAr}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MushafEdition.entries.forEach { edition ->
                        val isSelected = state.userPrefs.mushafEdition == edition
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.setMushafEdition(edition) }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${if (isSelected) "✓ " else ""}${edition.titleAr}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                    ) {
                                        Text(
                                            text = edition.badgeAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = edition.publisherAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = edition.descriptionAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                SettingSwitchRow(
                    title = "إبقاء الشاشة مضاءة أثناء القراءة",
                    subtitle = "منع انطفاء شاشة الهاتف أثناء التلاوة",
                    checked = state.userPrefs.keepScreenOn,
                    onCheckedChange = viewModel::setKeepScreenOn
                )
                SettingSwitchRow(
                    title = "اهتزاز لطيف عند تقليب الصفحات",
                    subtitle = "استجابة لمسية خفيفة عند الانتقال بين صفحات المصحف",
                    checked = state.userPrefs.hapticPageTurn,
                    onCheckedChange = viewModel::setHapticPageTurn
                )
                SettingSwitchRow(
                    title = "بدء القراءة بوضع ملء الشاشة",
                    subtitle = "إخفاء الأشرطة تلقائياً عند فتح المصحف",
                    checked = state.userPrefs.autoFullScreenOnRead,
                    onCheckedChange = viewModel::setAutoFullScreenOnRead
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                val dlState = state.mushafDownloadState
                Text(
                    text = if (dlState.isFullMushafDownloaded) {
                        "المصحف الكامل محفوظ محلياً (${dlState.downloadedPages} صفحة)"
                    } else {
                        "تنزيل المصحف الشريف كاملاً (٦٠٤ صفحة للعمل بدون إنترنت)"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                if (dlState.isDownloading) {
                    LinearProgressIndicator(
                        progress = { dlState.progressPercent / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!dlState.isFullMushafDownloaded) {
                        Button(
                            onClick = viewModel::downloadFullMushaf,
                            enabled = !dlState.isDownloading,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تنزيل المصحف الكامل")
                        }
                    } else {
                        OutlinedButton(
                            onClick = viewModel::deleteFullMushaf,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("حذف نسخة المصحف")
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                // كتب التفسير المعتمد للعمل أونلاين أو تنزيلها بدون نت
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "كتب التفسير المعتمد (${state.tafsirBooks.size} كتب)",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "${state.tafsirDownloadState.downloadedBookIds.size} محمّل",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                state.tafsirDownloadState.errorMessage?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.tafsirBooks.forEach { book ->
                        val isDefault = state.userPrefs.selectedTafsirBookId == book.id
                        val isDownloaded = book.id in state.tafsirDownloadState.downloadedBookIds
                        val isDownloading = state.tafsirDownloadState.downloadingBookId == book.id
                        val actualSizeMb = state.tafsirDownloadState.bookSizesMb[book.id]

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDefault) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isDefault) 1.5.dp else 1.dp,
                                    color = if (isDefault) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.selectTafsirBook(book.id) }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${if (isDefault) "✓ " else ""}${book.titleAr}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (isDownloaded && actualSizeMb != null) {
                                                "${book.authorAr} · محفوظ (${"%.1f".format(actualSizeMb)} MB)"
                                            } else {
                                                "${book.authorAr} · ${book.approxSizeMb}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    if (isDownloaded) {
                                        OutlinedButton(
                                            onClick = { viewModel.deleteTafsirBook(book.id) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("حذف", fontSize = 11.sp)
                                        }
                                    } else {
                                        Button(
                                            onClick = { viewModel.downloadTafsirBook(book.id) },
                                            enabled = state.tafsirDownloadState.downloadingBookId == null,
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isDownloading) "${state.tafsirDownloadState.progressPercent}%" else "تنزيل",
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                                if (isDownloading) {
                                    LinearProgressIndicator(
                                        progress = { state.tafsirDownloadState.progressPercent / 100f },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ٣. الصوتيات والشيوخ والتخزين
        item {
            SettingsCard(title = "تلاوات الشيوخ والتخزين") {
                SettingSwitchRow(
                    title = "التحميل عبر Wi-Fi فقط",
                    subtitle = "عدم استهلاك بيانات الهاتف عند تنزيل السور",
                    checked = state.userPrefs.wifiOnlyDownload,
                    onCheckedChange = viewModel::setWifiOnlyDownload
                )
                SettingSwitchRow(
                    title = "حفظ السور تلقائياً أثناء الاستماع",
                    subtitle = "توفير التلاوات تلقائياً للاستماع وراديو بدون نت",
                    checked = state.userPrefs.autoCacheAfterListen,
                    onCheckedChange = viewModel::setAutoCacheAfterListen
                )
                SettingSwitchRow(
                    title = "جودة موفّرة للمساحة والإنترنت (ضغط ذكي)",
                    subtitle = "تقليل حجم تلاوات الشيوخ والسور المحفوظة ~60% بصوت صافٍ",
                    checked = state.userPrefs.audioDataSaverEnabled,
                    onCheckedChange = viewModel::setAudioDataSaverEnabled
                )
                SettingSwitchRow(
                    title = "نطق البسملة في بداية كل سورة",
                    subtitle = "تعمل لجميع القراء بصوتهم أو بصوت الشيخ العفاسي عند عدم توفرها (عدا الفاتحة والتوبة)",
                    checked = state.userPrefs.autoPlayBismillah,
                    onCheckedChange = viewModel::setAutoPlayBismillah
                )
                SettingSwitchRow(
                    title = "الاستعاذة عند بدء جلسة التلاوة",
                    subtitle = "تعمل لجميع القراء: بصوت ٢١ قارئاً أصلياً وبصوت الشيخ العفاسي لباقي القراء",
                    checked = state.userPrefs.autoPlayIstiadhah,
                    onCheckedChange = viewModel::setAutoPlayIstiadhah
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("التلاوات المحفوظة للشيوخ", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${state.downloadedAudioFiles.size} سورة · ${"%.1f".format(state.totalAudioSizeMb)} MB",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (state.downloadedAudioFiles.isNotEmpty()) {
                        OutlinedButton(onClick = viewModel::deleteAllAudio) {
                            Text("حذف الكل")
                        }
                    }
                }

                if (state.downloadedAudioFiles.isNotEmpty() || state.isCompressingAudio || state.compressionStatusText != null) {
                    OutlinedButton(
                        enabled = !state.isCompressingAudio && state.downloadedAudioFiles.isNotEmpty(),
                        onClick = viewModel::compressSavedSurahsNow,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (state.isCompressingAudio) "جاري ضغط التلاوات المحفوظة..."
                            else "ضغط السور المحفوظة الآن لتوفير المساحة"
                        )
                    }
                    if (state.isCompressingAudio) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    state.compressionStatusText?.let { statusText ->
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onOpenStorageManagement() }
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "إدارة التخزين والذاكرة المؤقتة",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "عرض وحذف السور المحملة أو مسح ذاكرة التخزين المؤقت · ${"%.1f".format(state.totalUsedStorageMb)} MB",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "فتح إدارة التخزين",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // ٤. مواقيت الصلاة والأذان
        item {
            SettingsCard(title = "مواقيت الصلاة والأذان") {
                SettingSwitchRow(
                    title = "إشعار دائم بوقت الصلاة القادمة والمتبقي عليها",
                    subtitle = "عرض اسم الصلاة القادمة والعد التنازلي الحي في شريط الإشعارات",
                    checked = state.prayerSettings.showNextPrayerNotification,
                    onCheckedChange = viewModel::setShowNextPrayerNotification
                )
                SettingSwitchRow(
                    title = "إيقاف الأذان عند قلب الهاتف",
                    subtitle = "كتم صوت الأذان فوراً عند وضع الشاشة للأسفل",
                    checked = state.prayerSettings.flipToSilenceEnabled,
                    onCheckedChange = viewModel::setFlipToSilence
                )
                SettingSwitchRow(
                    title = "تشغيل الفلاش مع الأذان",
                    subtitle = "وميض فلاش الكاميرا تلقائياً طوال تنبيه الأذان",
                    checked = state.prayerSettings.flashWithAdhanEnabled,
                    onCheckedChange = viewModel::setFlashWithAdhan
                )
                SettingSwitchRow(
                    title = "تشغيل الاهتزاز (Vibration) مع الأذان",
                    subtitle = "اهتزاز مستمر للهاتف عند دخول وقت الصلاة",
                    checked = state.prayerSettings.vibrateWithAdhanEnabled,
                    onCheckedChange = viewModel::setVibrateWithAdhan
                )
                SettingSwitchRow(
                    title = "التكبيرات",
                    subtitle = "تشغيل ٤ تكبيرات فقط بدلاً من الأذان الكامل",
                    checked = state.prayerSettings.shortTwoTakbirsOnly,
                    onCheckedChange = viewModel::setShortTwoTakbirs
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                Text("طريقة حساب المواقيت", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalculationMethod.entries.forEach { method ->
                        FilterChip(
                            selected = state.prayerSettings.calculationMethod == method,
                            onClick = { viewModel.setCalculationMethod(method) },
                            label = { Text(method.titleAr) }
                        )
                    }
                }
            }
        }

        // ٥. عن التطبيق وسياسة الخصوصية (بداخل قسم الإعدادات)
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAboutDetails = !showAboutDetails },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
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
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .clickable { showDeveloperDialog = true }
                            )
                            Column {
                                Text(
                                    text = "عن التطبيق",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (BuildConfig.IS_BETA) {
                                        "رفيق القرآن — نسخة تجريبية خاصة (${BuildConfig.VERSION_NAME})"
                                    } else {
                                        "رفيق القرآن — الإصدار النهائي ${BuildConfig.VERSION_NAME}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = if (showAboutDetails) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null
                        )
                    }

                    AnimatedVisibility(visible = showAboutDetails) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                            OutlinedButton(
                                enabled = !isCheckingUpdate && !isInstallingUpdate,
                                onClick = {
                                    isCheckingUpdate = true
                                    updateCheckStatus = "جاري البحث عن تحديث جديد على GitHub..."
                                    coroutineScope.launch {
                                        when (val result = AppUpdateChecker.checkForUpdatesDetailed(BuildConfig.VERSION_CODE)) {
                                            is UpdateCheckResult.Available -> {
                                                foundUpdate = result.info
                                                updateCheckStatus = "يتوفر تحديث جديد (${result.info.latestVersionName}): ${result.info.releaseNotes}"
                                            }
                                            UpdateCheckResult.UpToDate -> {
                                                foundUpdate = null
                                                updateCheckStatus = if (BuildConfig.IS_BETA) {
                                                    "✓ أنت تستخدم أحدث نسخة تجريبية حالياً (${BuildConfig.VERSION_NAME}) وجاهزة لاستقبال التحديثات الجديدة"
                                                } else {
                                                    "✓ أنت تستخدم أحدث إصدار حالياً (${BuildConfig.VERSION_NAME})"
                                                }
                                            }
                                            is UpdateCheckResult.RepoNotAccessible -> {
                                                foundUpdate = null
                                                updateCheckStatus = "تعذر الوصول للتحديثات على (${result.repoSlug}) — رمز ${result.httpCode}. تأكد أن المستودع على GitHub عام (Public) وأن البناء منشور في Releases."
                                            }
                                            UpdateCheckResult.NetworkError -> {
                                                foundUpdate = null
                                                updateCheckStatus = "تعذر الاتصال بخادم GitHub، تأكد من اتصال الإنترنت وحاول مجدداً."
                                            }
                                        }
                                        isCheckingUpdate = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SystemUpdate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isCheckingUpdate) "جاري الفحص..." else "التحقق من التحديثات والتثبيت التلقائي")
                            }

                            updateCheckStatus?.let { status ->
                                Text(
                                    text = status,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (foundUpdate != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            foundUpdate?.let { update ->
                                Button(
                                    enabled = !isInstallingUpdate,
                                    onClick = {
                                        isInstallingUpdate = true
                                        updateDownloadProgress = 0
                                        coroutineScope.launch {
                                            val result = AppUpdateChecker.downloadAndInstall(
                                                context = context,
                                                downloadUrl = update.downloadUrl,
                                                expectedVersionCode = update.latestVersionCode,
                                                onProgress = { pct -> updateDownloadProgress = pct }
                                            )
                                            isInstallingUpdate = false
                                            updateCheckStatus = when (result) {
                                                UpdateInstallResult.InstallerLaunched -> "تم تجهيز التحديث للتثبيت فوق النسخة الحالية."
                                                UpdateInstallResult.OpenedInBrowser -> "تم فتح صفحة التحديث في المتصفح."
                                                UpdateInstallResult.PermissionRequired -> "يرجى السماح بالتثبيت من هذا المصدر ثم الضغط مجدداً."
                                                is UpdateInstallResult.Error -> result.message
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(if (isInstallingUpdate) "جاري التنزيل ($updateDownloadProgress%)..." else "تثبيت الإصدار ${update.latestVersionName} فوق التطبيق الحالي")
                                }
                                if (isInstallingUpdate) {
                                    LinearProgressIndicator(
                                        progress = { (updateDownloadProgress / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            Text(
                                text = "تطبيق أندرويد أصلي بـ Kotlin وJetpack Compose يضم المصحف الشريف كاملاً بالصفحات والصفح والتكبير بالإصبعين، مكتبة كبيرة من الشيوخ والروايات، التسميع الصوتي، مواقيت الصلاة والأذان بأصوات كثيرة للمؤذنين والقبلة، إذاعات القرآن الكريم، وحصن المسلم والمسبحة (مع زيادة الأدعية والأذكار).",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("إعداد التطبيق والتواصل", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "• إعداد: الفقير إلى الله ممدوح إدريس صديق\n• موبايل: +201021115587",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Button(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse("https://facebook.com/Alidrisi.soft")
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2))
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                ) {
                                    Text(
                                        text = "f",
                                        color = Color(0xFF1877F2),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "برامج الإدريسي",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("دعاء للمعد ولوالديه", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "اللهم اغفر لعبدك الفقير إليك ممدوح إدريس صديق ولوالديه، وارحمهما كما ربياه صغيراً، واجعل هذا العمل خالصاً لوجهك الكريم وصدقةً جاريةً له ولوالديه، وبارك له في عمره وأهله، واجمعهم في الفردوس الأعلى من الجنة.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            Text("المصادر المعتمدة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "• النص العثماني والتفسير الميسر: مجمع الملك فهد لطباعة المصحف الشريف.\n• التفاسير: السعدي وابن كثير.\n• الأذكار: حصن المسلم (مع زيادة الأدعية والدعاء).\n• التلاوات والإذاعات: mp3quran.net وإذاعات القرآن المباشرة.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text("سياسة الخصوصية", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "• الموقع الجغرافي والميكروفون ومستشعر الضوء تُستخدم محلياً على جهازك فقط للمواقيت والقبلة والتسميع والقراءة الليلية التلقائية.\n• جميع التفضيلات ومواضع القراءة محفوظة محلياً عبر DataStore ولا تُرسل لأي جهة خارجية.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeveloperDialog) {
        DeveloperDuaaDialog(onDismiss = { showDeveloperDialog = false })
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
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
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun StorageManagementScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedQariFilter by remember { mutableStateOf("الكل") }
    var confirmClearAll by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val qariFilters = remember(state.downloadedAudioFiles) {
        listOf("الكل") + state.downloadedAudioFiles.map { it.qariNameAr }.distinct()
    }
    val visibleFiles = remember(state.downloadedAudioFiles, selectedQariFilter) {
        if (selectedQariFilter == "الكل") {
            state.downloadedAudioFiles
        } else {
            state.downloadedAudioFiles.filter { it.qariNameAr == selectedQariFilter }
        }
    }

    val totalMb = state.totalUsedStorageMb.coerceAtLeast(0.01)
    val audioFraction = (state.totalAudioSizeMb / totalMb).toFloat().coerceIn(0f, 1f)
    val mushafFraction = (state.mushafSizeMb / totalMb).toFloat().coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ملخص المساحة الكلية والتوزيع
        item {
            SettingsCard(title = "إدارة التخزين والذاكرة المؤقتة") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "المساحة الإجمالية المستخدمة",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${"%.1f".format(state.totalUsedStorageMb)} MB",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // شريط التوزيع البصري
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    if (audioFraction > 0f) {
                        Box(
                            modifier = Modifier
                                .weight(audioFraction.coerceAtLeast(0.02f))
                                .height(10.dp)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                    if (mushafFraction > 0f) {
                        Box(
                            modifier = Modifier
                                .weight(mushafFraction.coerceAtLeast(0.02f))
                                .height(10.dp)
                                .background(Color(0xFFD97706))
                        )
                    }
                    val rest = (1f - audioFraction - mushafFraction).coerceAtLeast(0.02f)
                    Box(modifier = Modifier.weight(rest).height(10.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StorageMetricBox(
                        label = "التلاوات",
                        value = "${"%.1f".format(state.totalAudioSizeMb)} MB",
                        sub = "${state.downloadedAudioFiles.size} سورة",
                        modifier = Modifier.weight(1f)
                    )
                    StorageMetricBox(
                        label = "المصحف",
                        value = "${"%.1f".format(state.mushafSizeMb)} MB",
                        sub = "${state.mushafDownloadState.downloadedPages}/604 ص",
                        modifier = Modifier.weight(1f)
                    )
                    StorageMetricBox(
                        label = "المؤقتة",
                        value = "${"%.2f".format(state.cacheSizeMb)} MB",
                        sub = "ملفات الكاش",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (statusBanner != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF10A349).copy(alpha = 0.12f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF10A349).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = statusBanner.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF047857),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // السور المحملة للاستماع بدون إنترنت
        item {
            SettingsCard(title = "السور المحملة (بدون إنترنت) · ${state.downloadedAudioFiles.size}") {
                if (qariFilters.size > 2) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        qariFilters.forEach { filter ->
                            FilterChip(
                                selected = selectedQariFilter == filter,
                                onClick = { selectedQariFilter = filter },
                                label = { Text(filter) }
                            )
                        }
                    }
                }

                if (visibleFiles.isEmpty()) {
                    Text(
                        text = "لا توجد سور محملة للاستماع بدون إنترنت حالياً.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    if (state.downloadedAudioFiles.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    viewModel.deleteAllAudio()
                                    selectedQariFilter = "الكل"
                                    statusBanner = "تم حذف جميع التلاوات المحملة بنجاح."
                                }
                            ) {
                                Text("حذف كل السور", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        items(visibleFiles, key = { "${it.qariId}_${it.surahNumber}" }) { file ->
            val sizeMb = file.sizeBytes / (1024.0 * 1024.0)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        RoundedCornerShape(12.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = "سورة ${file.surahNameAr} (#${file.surahNumber})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${file.qariNameAr} · ${"%.1f".format(sizeMb)} MB",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            viewModel.deleteSurah(file.qariId, file.surahNumber)
                            statusBanner = "تم حذف سورة ${file.surahNameAr} (${"%.1f".format(sizeMb)} MB)."
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "حذف سورة ${file.surahNameAr}",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        // نسخة المصحف الكامل
        item {
            SettingsCard(title = "نسخة المصحف المحلي") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Book,
                            contentDescription = null,
                            tint = Color(0xFFD97706)
                        )
                        Column {
                            Text(
                                text = if (state.mushafDownloadState.isFullMushafDownloaded) {
                                    "المصحف الكامل محفوظ (${state.mushafDownloadState.downloadedPages} صفحة)"
                                } else {
                                    "المصحف الكامل غير محمّل محلياً"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${"%.1f".format(state.mushafSizeMb)} MB",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (state.mushafDownloadState.isFullMushafDownloaded) {
                        OutlinedButton(
                            onClick = {
                                viewModel.deleteFullMushaf()
                                statusBanner = "تم حذف نسخة المصحف المحلية وتوفير المساحة."
                            }
                        ) {
                            Text("حذف")
                        }
                    }
                }
            }
        }

        // مسح ذاكرة التخزين المؤقت بالكامل
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.28f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.error.copy(alpha = 0.35f),
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "تنظيف الذاكرة المؤقتة وتوفير المساحة",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "يحذف جميع التلاوات المحملة ونسخة المصحف وملفات الكاش المؤقتة مع الاحتفاظ بمواضع القراءة والمفضلة والإعدادات.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!confirmClearAll) {
                        Button(
                            onClick = { confirmClearAll = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("مسح ذاكرة التخزين المؤقت بالكامل")
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.clearAllCache()
                                    confirmClearAll = false
                                    selectedQariFilter = "الكل"
                                    statusBanner = "تم مسح ذاكرة التخزين المؤقت بالكامل بنجاح."
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("تأكيد المسح")
                            }
                            OutlinedButton(
                                onClick = { confirmClearAll = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("إلغاء")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StorageMetricBox(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(text = sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
