package com.rafiq.quran.ui.home

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.rafiq.quran.BuildConfig
import com.rafiq.quran.R
import com.rafiq.quran.data.model.QuranFontChoice
import com.rafiq.quran.ui.theme.fontFamilyForChoice
import com.rafiq.quran.update.AppUpdateChecker
import com.rafiq.quran.update.UpdateCheckResult
import com.rafiq.quran.update.UpdateInfo
import com.rafiq.quran.update.UpdateInstallResult
import kotlinx.coroutines.launch

@Composable
fun DeveloperDuaaDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    var copiedPhone by remember { mutableStateOf(false) }
    var copiedDuaa by remember { mutableStateOf(false) }
    var hasPrayed by remember { mutableStateOf(false) }
    var amenCount by remember { mutableIntStateOf(12) }

    var isCheckingUpdate by remember { mutableStateOf(false) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var updateProgress by remember { mutableIntStateOf(0) }
    var foundUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
    var updateStatusText by remember { mutableStateOf<String?>(null) }

    suspend fun runUpdateCheck() {
        isCheckingUpdate = true
        updateStatusText = "جاري البحث عن التحديثات..."
        when (val result = AppUpdateChecker.checkForUpdatesDetailed(BuildConfig.VERSION_CODE)) {
            is UpdateCheckResult.Available -> {
                foundUpdate = result.info
                updateStatusText = "يتوفر تحديث جديد (${result.info.latestVersionName}): ${result.info.releaseNotes}"
            }
            UpdateCheckResult.UpToDate -> {
                foundUpdate = null
                updateStatusText = "✓ أنت تستخدم أحدث إصدار حالياً (${BuildConfig.VERSION_NAME})"
            }
            is UpdateCheckResult.RepoNotAccessible -> {
                foundUpdate = null
                updateStatusText = "تعذر الوصول للتحديثات (${result.httpCode}) — تأكد أن المستودع عام ومنشور في Releases."
            }
            UpdateCheckResult.NetworkError -> {
                foundUpdate = null
                updateStatusText = "تعذر الاتصال بخادم التحديثات، تحقق من الإنترنت."
            }
        }
        isCheckingUpdate = false
    }

    LaunchedEffect(Unit) {
        runUpdateCheck()
    }

    val goldColor = Color(0xFFD4AF37)
    val emeraldDark = Color(0xFF0B3D35)
    val emeraldDeep = Color(0xFF05211D)
    val warmCream = MaterialTheme.colorScheme.surface

    val fullDuaaText = """
        ﴿ رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ ﴾

        اللَّهُمَّ اغْفِرْ لِعَبْدِكَ الْفَقِيرِ إِلَيْكَ مَمْدُوحْ إِدْرِيسْ صِدِّيقْ وَلِوَالِدَيْهِ، وَارْحَمْهُمَا كَمَا رَبَّيَاهُ صَغِيرًا.
        اللَّهُمَّ اجْعَلْ هَذَا الْعَمَلَ الْمُبَارَكَ (تطبيق رفيق القرآن) صَدَقَةً جَارِيَةً عَنْهُ وَعَنْ وَالِدَيْهِ إِلَى يَوْمِ الدِّينِ، وَتَقَبَّلْهُ يَا رَبَّنَا بِقَبُولٍ حَسَنٍ.
        اللَّهُمَّ بَارِكْ لَهُ فِي عُمُرِهِ وَعَمَلِهِ وَرِزْقِهِ وَأَهْلِهِ وَذُرِّيَّتِهِ، وَفَرِّجْ هَمَّهُ وَاقْضِ حَاجَتَهُ، وَأَسْكِنْهُ وَوَالِدَيْهِ الْفِرْدَوْسَ الأَعْلَىٰ مِنَ الْجَنَّةِ مَعَ النَّبِيِّينَ وَالصِّدِّيقِينَ وَالشُّهَدَاءِ وَالصَّالِحِينَ.. آمِينَ يَا رَبَّ الْعَالَمِينَ.

        — مُعِدّ تطبيق رفيق القرآن: ممدوح إدريس صديق (هاتف: 01021115587)
    """.trimIndent()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = warmCream,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.93f)
                .border(2.dp, goldColor.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "إغلاق",
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "أيقونة رفيق القرآن",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .border(2.dp, goldColor, RoundedCornerShape(18.dp))
                        )
                        Text(
                            text = "رفيق القرآن — الإصدار ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // بطاقة البحث عن تحديثات التطبيق (تحت أيقونة التطبيق وفوق اسم المُعِدّ)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.30f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.38f),
                            RoundedCornerShape(16.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                    imageVector = Icons.Rounded.SystemUpdate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "تحديثات التطبيق",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        updateStatusText?.let { status ->
                            Text(
                                text = status,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (foundUpdate != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (isDownloadingUpdate) {
                            LinearProgressIndicator(
                                progress = { (updateProgress / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "جاري تنزيل التحديث: $updateProgress%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                enabled = !isCheckingUpdate && !isDownloadingUpdate,
                                onClick = {
                                    coroutineScope.launch { runUpdateCheck() }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SystemUpdate,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isCheckingUpdate) "جاري الفحص..." else "البحث عن التحديثات",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            foundUpdate?.let { update ->
                                Button(
                                    enabled = !isDownloadingUpdate,
                                    onClick = {
                                        isDownloadingUpdate = true
                                        updateProgress = 0
                                        coroutineScope.launch {
                                            val res = AppUpdateChecker.downloadAndInstall(
                                                context = context,
                                                downloadUrl = update.downloadUrl,
                                                onProgress = { pct -> updateProgress = pct }
                                            )
                                            isDownloadingUpdate = false
                                            updateStatusText = when (res) {
                                                UpdateInstallResult.InstallerLaunched -> "تم تنزيل التحديث وفتح شاشة التثبيت."
                                                UpdateInstallResult.OpenedInBrowser -> "تم فتح رابط التحميل في المتصفح."
                                                UpdateInstallResult.PermissionRequired -> "فعّل السماح بالتثبيت من هذا المصدر ثم اضغط تحديث مجدداً."
                                                is UpdateInstallResult.Error -> res.message
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (isDownloadingUpdate) "جاري التنزيل..." else "تحديث الآن",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // بيانات اسم المُعِدّ
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = goldColor.copy(alpha = 0.16f),
                        modifier = Modifier.border(1.dp, goldColor.copy(alpha = 0.4f), RoundedCornerShape(999.dp))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFB45309),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "مُعِدّ ومطور تطبيق رفيق القرآن",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E)
                            )
                        }
                    }

                    Text(
                        text = "ممدوح إدريس صديق",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "الفقير إلى عفو ربه ورضوانه",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // صندوق بيانات الاتصال المباشر المنظم
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, goldColor.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "بيانات التواصل المباشر مع المُعِدّ",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "مصر (EG)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Call,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "رقم الهاتف والموبايل",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "01021115587",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString("01021115587"))
                                    copiedPhone = true
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (copiedPhone) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (copiedPhone) "تم النسخ" else "نسخ الرقم",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Button(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_DIAL, Uri.parse("tel:+201021115587"))
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857))
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("اتصال", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    runCatching {
                                        val msg = Uri.encode("السلام عليكم ورحمة الله وبركاته، جزاكم الله خيراً على تطبيق رفيق القرآن المبارك.")
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/201021115587?text=$msg"))
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                            ) {
                                Icon(Icons.Rounded.Message, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("واتساب", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(
                                                Intent.ACTION_SENDTO,
                                                Uri.parse("mailto:mamdouhidris78@gmail.com")
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                            ) {
                                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("إيميل", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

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
                    }
                }

                // لوحة الدعاء المباركة للمُعِدّ ووالديه
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.verticalGradient(listOf(emeraldDark, emeraldDeep)))
                        .border(1.5.dp, goldColor.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "دعاء مبارك لمُعِدّ التطبيق ولوالديه",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFCD34D),
                            textAlign = TextAlign.Center
                        )
                        HorizontalDivider(color = goldColor.copy(alpha = 0.32f))

                        val amiriFont = remember { fontFamilyForChoice(QuranFontChoice.AMIRI_CLASSIC) }

                        Text(
                            text = "﴿ رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ ﴾",
                            style = MaterialTheme.typography.bodyLarge,
                            fontFamily = amiriFont,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFEF3C7),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "[سورة إبراهيم: 41]",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFDE68A).copy(alpha = 0.8f)
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.25f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, goldColor.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "اللَّهُمَّ اغْفِرْ لِعَبْدِكَ الْفَقِيرِ إِلَيْكَ مَمْدُوحْ إِدْرِيسْ صِدِّيقْ وَلِوَالِدَيْهِ، وَارْحَمْهُمَا كَمَا رَبَّيَاهُ صَغِيرًا.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = amiriFont,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFFEF3C7),
                                    lineHeight = 26.sp
                                )
                                Text(
                                    text = "اللَّهُمَّ اجْعَلْ هَذَا الْعَمَلَ الْمُبَارَكَ (تطبيق رفيق القرآن) صَدَقَةً جَارِيَةً عَنْهُ وَعَنْ وَالِدَيْهِ إِلَى يَوْمِ الدِّينِ، وَتَقَبَّلْهُ يَا رَبَّنَا بِقَبُولٍ حَسَنٍ، وَثَقِّلْ بِهِ مَوَازِينَهُمْ يَوْمَ الْقِيَامَةِ.",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = amiriFont,
                                    color = Color(0xFFECFDF5),
                                    lineHeight = 24.sp
                                )
                                Text(
                                    text = "اللَّهُمَّ بَارِكْ لَهُ فِي عُمُرِهِ وَعَمَلِهِ وَرِزْقِهِ وَأَهْلِهِ وَذُرِّيَّتِهِ، وَفَرِّجْ هَمَّهُ وَاقْضِ حَاجَتَهُ، وَأَسْكِنْهُ وَوَالِدَيْهِ الْفِرْدَوْسَ الأَعْلَىٰ مِنَ الْجَنَّةِ مَعَ النَّبِيِّينَ وَالصِّدِّيقِينَ وَالشُّهَدَاءِ وَالصَّالِحِينَ.. آمِينَ يَا رَبَّ الْعَالَمِينَ.",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = amiriFont,
                                    color = Color(0xFFECFDF5),
                                    lineHeight = 24.sp
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (!hasPrayed) {
                                        hasPrayed = true
                                        amenCount += 1
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (hasPrayed) Color(0xFFFCD34D) else Color(0xFFF59E0B),
                                    contentColor = Color(0xFF042F2E)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = if (hasPrayed) Color(0xFFBE123C) else Color(0xFF042F2E),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (hasPrayed) "جزاك الله خيراً ($amenCount)" else "آمِينَ يَا رَبَّ الْعَالَمِينَ ($amenCount)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(fullDuaaText))
                                    copiedDuaa = true
                                    runCatching {
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, fullDuaaText)
                                        }
                                        context.startActivity(Intent.createChooser(share, "مشاركة الدعاء"))
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFEF3C7))
                            ) {
                                Icon(
                                    imageVector = if (copiedDuaa) Icons.Rounded.Check else Icons.Rounded.Share,
                                    contentDescription = "مشاركة الدعاء",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("إغلاق", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
