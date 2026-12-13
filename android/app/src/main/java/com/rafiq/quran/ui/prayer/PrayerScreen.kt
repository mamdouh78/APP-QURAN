package com.rafiq.quran.ui.prayer

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafiq.quran.data.model.CalculationMethod
import com.rafiq.quran.data.model.GeoLocationDirectory
import com.rafiq.quran.data.model.PrayerCatalog
import com.rafiq.quran.data.model.PrayerType
import com.rafiq.quran.data.model.QiblaCalibrationAlgorithm
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.roundToInt

private enum class PrayerSubTab(val titleAr: String) {
    TIMES("مواقيت الصلاة"),
    QIBLA("بوصلة القبلة"),
    ADHAN_SETTINGS("الأذان والحساب")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerScreen(
    viewModel: PrayerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(PrayerSubTab.TIMES) }
    var muezzinPickerTarget by remember { mutableStateOf<PrayerType?>(null) }
    var muezzinPickerApplyAll by remember { mutableStateOf(false) }
    var muezzinSearchQuery by remember { mutableStateOf("") }

    val openMuezzinPicker: (PrayerType?, Boolean) -> Unit = { prayer, applyAll ->
        muezzinSearchQuery = ""
        muezzinPickerTarget = prayer
        muezzinPickerApplyAll = applyAll
    }
    val closeMuezzinPicker: () -> Unit = {
        viewModel.stopMuezzinPreview()
        muezzinPickerTarget = null
        muezzinPickerApplyAll = false
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results.values.any { it }
        if (granted) {
            viewModel.refreshGpsLocation()
        }
    }

    val triggerAutoGps = {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            viewModel.refreshGpsLocation()
        } else {
            locationLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // بطاقة الصلاة التالية والعد التنازلي والموقع الجغرافي
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${state.settings.countryNameAr} · ${state.settings.governorateNameAr} · ${state.settings.areaNameAr}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = state.nextPrayer?.let { "الصلاة التالية: ${it.type.titleAr}" }
                                    ?: "مواقيت الصلاة",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { activeTab = PrayerSubTab.ADHAN_SETTINGS }) {
                                Text("تغيير المكان", fontSize = 12.sp)
                            }
                            IconButton(onClick = triggerAutoGps) {
                                if (state.isLocatingGps) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.MyLocation,
                                        contentDescription = "تحديد الموقع تلقائياً",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = state.countdownText,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${state.settings.calculationMethod.titleAr} · ${if (state.settings.useGpsLocation) "تلقائي (GPS)" else "اختيار يدوي"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // شريط التبويبات الداخلية
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PrayerSubTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.titleAr) }
                    )
                }
            }
        }

        when (activeTab) {
            PrayerSubTab.TIMES -> {
                items(state.dailyTimes, key = { it.type.name }) { item ->
                    val offset = state.settings.manualOffsetsMinutes[item.type] ?: 0
                    val enabled = state.settings.enabledPrayers.contains(item.type)
                    val assignedMuezzinId = if (state.settings.shortTwoTakbirsOnly) {
                        "two_takbirs_short"
                    } else {
                        state.settings.prayerMuezzinIds[item.type] ?: "alafasy_adhan"
                    }
                    val assignedMuezzin = PrayerCatalog.findMuezzinById(assignedMuezzinId)

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (item.isNext) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.type.titleAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = if (item.isNext) FontWeight.Bold else FontWeight.Medium
                                    )
                                    if (offset != 0) {
                                        Text(
                                            text = "تعديل يدوي: ${if (offset > 0) "+$offset" else offset} د",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "%02d:%02d".format(item.dateTime.hour, item.dateTime.minute),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.isNext) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    if (item.type.isAdhanEligible) {
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Switch(
                                            checked = enabled,
                                            onCheckedChange = { viewModel.togglePrayerEnabled(item.type, it) }
                                        )
                                    }
                                }
                            }

                            if (item.type.isAdhanEligible) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                        modifier = Modifier
                                            .weight(1f, fill = false)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(enabled = !state.settings.shortTwoTakbirsOnly) {
                                                openMuezzinPicker(item.type, false)
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.VolumeUp,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "المؤذن: ${assignedMuezzin.nameAr}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (!state.settings.shortTwoTakbirsOnly) {
                                                Text(
                                                    text = "· معاينة",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Icon(
                                                    imageVector = Icons.Rounded.ArrowDropDown,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }

                                    val isPreviewing = state.previewingMuezzinId == assignedMuezzin.id
                                    val dlStatus = state.muezzinDownloadStates[assignedMuezzin.id]
                                    val isOfflineReady = assignedMuezzin.isShortTakbirOnly ||
                                        dlStatus?.phase == MuezzinDownloadPhase.DOWNLOADED
                                    val isDownloading = dlStatus?.phase == MuezzinDownloadPhase.DOWNLOADING

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (isDownloading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(14.dp),
                                                strokeWidth = 2.dp
                                            )
                                            Text(
                                                text = "${dlStatus?.progressPercent ?: 0}%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        } else if (isOfflineReady) {
                                            Icon(
                                                imageVector = Icons.Rounded.CloudDone,
                                                contentDescription = "محفوظ ويعمل بدون إنترنت",
                                                tint = Color(0xFF10A349),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        } else {
                                            IconButton(
                                                onClick = {
                                                    viewModel.downloadMuezzinVoice(
                                                        assignedMuezzin.id,
                                                        forceRedownload = true
                                                    )
                                                },
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CloudDownload,
                                                    contentDescription = "تحميل للتشغيل بدون إنترنت",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        IconButton(
                                            onClick = { viewModel.previewMuezzinVoice(assignedMuezzin) },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isPreviewing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                                contentDescription = if (isPreviewing) "إيقاف المعاينة" else "معاينة صوت المؤذن",
                                                tint = if (isPreviewing) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = viewModel::scheduleTestHeadsUpNotification,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("اختبار صوت الأذان والإشعار (بعد 3 ثوانٍ)")
                        }

                        OutlinedButton(
                            onClick = viewModel::previewAdhanAlertPopup,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تشغيل الأذان وشاشته الآن")
                        }
                    }
                }
            }

            PrayerSubTab.QIBLA -> {
                item {
                    QiblaCompassCard(
                        cityNameAr = state.settings.cityNameAr,
                        qiblaBearing = state.qiblaBearingDegrees,
                        distanceKm = state.distanceToKaabaKm,
                        azimuth = state.deviceAzimuthDegrees,
                        declinationDegrees = state.declinationDegrees,
                        pitchDegrees = state.pitchDegrees,
                        rollDegrees = state.rollDegrees,
                        manualOffsetDegrees = state.settings.qiblaManualOffsetDegrees,
                        needleRotation = state.qiblaNeedleRotationDegrees,
                        isAligned = state.isAlignedToQibla,
                        hasSensor = state.hasCompassSensor,
                        isSimulated = state.isCompassSimulated,
                        isAutoSweep = state.isCompassAutoSweep,
                        accuracyLabel = state.compassAccuracyLabelAr,
                        sensorSourceLabel = state.compassSensorSourceAr,
                        magneticFieldMicroTesla = state.magneticFieldMicroTesla,
                        hasMagneticInterference = state.hasMagneticInterference,
                        selectedAlgorithm = state.settings.qiblaAlgorithm,
                        onToggleSimulation = viewModel::toggleCompassSimulation,
                        onToggleAutoSweep = viewModel::toggleCompassAutoSweep,
                        onSimulatedAzimuthChange = viewModel::setSimulatedCompassAzimuth,
                        onOpenCalibration = viewModel::openCalibrationSheet
                    )
                }
            }

            PrayerSubTab.ADHAN_SETTINGS -> {
                // بطاقة فحص موثوقية الأذان في الخلفية (المنبهات الدقيقة، الإشعارات، استثناء البطارية)
                item {
                    val lifecycleOwner = LocalLifecycleOwner.current
                    var resumeTick by remember { mutableIntStateOf(0) }
                    DisposableEffect(lifecycleOwner) {
                        val observer = LifecycleEventObserver { _, event ->
                            if (event == Lifecycle.Event.ON_RESUME) {
                                resumeTick++
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                    }

                    val canExactAlarm = remember(resumeTick) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            val am = context.getSystemService(AlarmManager::class.java)
                            am?.canScheduleExactAlarms() == true
                        } else {
                            true
                        }
                    }
                    val hasPostNotifications = remember(resumeTick) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                        } else {
                            true
                        }
                    }
                    val isBatteryExempt = remember(resumeTick) {
                        val pm = context.getSystemService(PowerManager::class.java)
                        pm?.isIgnoringBatteryOptimizations(context.packageName) == true
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (canExactAlarm && hasPostNotifications && isBatteryExempt) {
                            Color(0xFF10A349).copy(alpha = 0.08f)
                        } else {
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (canExactAlarm && hasPostNotifications && isBatteryExempt) {
                                    Color(0xFF10A349).copy(alpha = 0.4f)
                                } else {
                                    Color(0xFFD97706).copy(alpha = 0.5f)
                                },
                                RoundedCornerShape(14.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "موثوقية الأذان في الخلفية",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "تأكد من تفعيل الأذونات التالية ليصدح الأذان في وقته حتى عند قفل الشاشة:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (canExactAlarm) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                        contentDescription = null,
                                        tint = if (canExactAlarm) Color(0xFF10A349) else Color(0xFFD97706),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text("المنبهات الدقيقة (Exact Alarms)", style = MaterialTheme.typography.bodySmall)
                                }
                                if (!canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    TextButton(onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(
                                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                                    Uri.parse("package:${context.packageName}")
                                                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            )
                                        }
                                    }) {
                                        Text("تفعيل", fontSize = 12.sp)
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (hasPostNotifications) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                        contentDescription = null,
                                        tint = if (hasPostNotifications) Color(0xFF10A349) else Color(0xFFD97706),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text("إشعارات الأذان والتنبيهات", style = MaterialTheme.typography.bodySmall)
                                }
                                if (!hasPostNotifications) {
                                    TextButton(onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                }
                                            )
                                        }
                                    }) {
                                        Text("تفعيل", fontSize = 12.sp)
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (isBatteryExempt) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                        contentDescription = null,
                                        tint = if (isBatteryExempt) Color(0xFF10A349) else Color(0xFFD97706),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text("استثناء توفير البطارية", style = MaterialTheme.typography.bodySmall)
                                }
                                if (!isBatteryExempt) {
                                    TextButton(onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(
                                                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                                    Uri.parse("package:${context.packageName}")
                                                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            )
                                        }.onFailure {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                )
                                            }
                                        }
                                    }) {
                                        Text("استثناء", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // تحديد الموقع الجغرافي: تلقائي عبر GPS أو اختيار البلد / المحافظة / المنطقة أو البحث بالاسم
                item {
                    val countries = remember { GeoLocationDirectory.countries() }
                    var selectedCountry by remember(state.settings.countryNameAr) {
                        mutableStateOf(
                            countries.firstOrNull { it == state.settings.countryNameAr } ?: countries.first()
                        )
                    }
                    val governorates = remember(selectedCountry) {
                        GeoLocationDirectory.governoratesFor(selectedCountry)
                    }
                    var selectedGovernorate by remember(selectedCountry, state.settings.governorateNameAr) {
                        mutableStateOf(
                            governorates.firstOrNull { it == state.settings.governorateNameAr }
                                ?: governorates.firstOrNull().orEmpty()
                        )
                    }
                    val areaOptions = remember(selectedCountry, selectedGovernorate) {
                        GeoLocationDirectory.areasFor(selectedCountry, selectedGovernorate)
                    }

                    var showCountryMenu by remember { mutableStateOf(false) }
                    var showGovMenu by remember { mutableStateOf(false) }
                    var showAreaMenu by remember { mutableStateOf(false) }
                    var locationSearchQuery by remember { mutableStateOf("") }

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
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "تحديد المكان الجغرافي",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "الحالي: ${state.settings.countryNameAr} · ${state.settings.governorateNameAr} · ${state.settings.areaNameAr}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = state.settings.useGpsLocation,
                                    onClick = {
                                        viewModel.setUseGpsLocationMode(true)
                                        triggerAutoGps()
                                    },
                                    label = { Text("تلقائي (GPS)") },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = !state.settings.useGpsLocation,
                                    onClick = { viewModel.setUseGpsLocationMode(false) },
                                    label = { Text("البلد / المحافظة / المنطقة") },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (state.settings.useGpsLocation) {
                                Button(
                                    onClick = triggerAutoGps,
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = !state.isLocatingGps
                                ) {
                                    if (state.isLocatingGps) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = Color.White
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.MyLocation,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("تحديد الموقع الحالي تلقائياً عبر GPS")
                                }
                            } else {
                                // البحث المباشر باسم المنطقة أو المحافظة أو البلد
                                OutlinedTextField(
                                    value = locationSearchQuery,
                                    onValueChange = {
                                        locationSearchQuery = it
                                        viewModel.searchLocationByName(it)
                                    },
                                    label = { Text("ابحث باسم المنطقة أو المحافظة أو البلد") },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Search, contentDescription = null)
                                    },
                                    trailingIcon = {
                                        if (locationSearchQuery.isNotEmpty()) {
                                            IconButton(onClick = {
                                                locationSearchQuery = ""
                                                viewModel.searchLocationByName("")
                                            }) {
                                                Icon(Icons.Rounded.Close, contentDescription = "مسح")
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (locationSearchQuery.isNotBlank() && state.locationSearchResults.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        state.locationSearchResults.take(6).forEach { result ->
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        viewModel.selectDirectoryArea(result)
                                                        locationSearchQuery = ""
                                                    }
                                            ) {
                                                Text(
                                                    text = "📍 ${result.fullDisplayNameAr}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                // قوائم الاختيار المتدرجة: البلد -> المحافظة -> المنطقة
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { showCountryMenu = true },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("الدولة / البلد: $selectedCountry")
                                            Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = showCountryMenu,
                                        onDismissRequest = { showCountryMenu = false }
                                    ) {
                                        countries.forEach { country ->
                                            DropdownMenuItem(
                                                text = { Text(country) },
                                                onClick = {
                                                    selectedCountry = country
                                                    val nextGov = GeoLocationDirectory.governoratesFor(country).firstOrNull().orEmpty()
                                                    selectedGovernorate = nextGov
                                                    GeoLocationDirectory.areasFor(country, nextGov).firstOrNull()?.let {
                                                        viewModel.selectDirectoryArea(it)
                                                    }
                                                    showCountryMenu = false
                                                }
                                            )
                                        }
                                    }
                                }

                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { showGovMenu = true },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("المحافظة / الإقليم: $selectedGovernorate")
                                            Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = showGovMenu,
                                        onDismissRequest = { showGovMenu = false }
                                    ) {
                                        governorates.forEach { gov ->
                                            DropdownMenuItem(
                                                text = { Text(gov) },
                                                onClick = {
                                                    selectedGovernorate = gov
                                                    GeoLocationDirectory.areasFor(selectedCountry, gov).firstOrNull()?.let {
                                                        viewModel.selectDirectoryArea(it)
                                                    }
                                                    showGovMenu = false
                                                }
                                            )
                                        }
                                    }
                                }

                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { showAreaMenu = true },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("المنطقة / المدينة: ${state.settings.areaNameAr}")
                                            Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = showAreaMenu,
                                        onDismissRequest = { showAreaMenu = false }
                                    ) {
                                        areaOptions.forEach { area ->
                                            DropdownMenuItem(
                                                text = { Text(area.areaAr) },
                                                onClick = {
                                                    viewModel.selectDirectoryArea(area)
                                                    showAreaMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            state.locationStatusMessage?.let { msg ->
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                            Text("طريقة الحساب المعتمدة", style = MaterialTheme.typography.titleMedium)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CalculationMethod.entries.forEach { method ->
                                    FilterChip(
                                        selected = state.settings.calculationMethod == method,
                                        onClick = { viewModel.selectCalculationMethod(method) },
                                        label = { Text(method.titleAr) }
                                    )
                                }
                            }
                        }
                    }
                }

                // خيارات الإشعار الدائم والأذان المختصر وقلب الهاتف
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
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("إشعار دائم على الموبايل بميعاد الصلاة والوقت المتبقي", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "عرض اسم الصلاة القادمة ووقتها والعد التنازلي المتبقي حياً ومثبتاً في شريط إشعارات الهاتف",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (state.settings.showNextPrayerNotification) {
                                        Text(
                                            text = "✓ الإشعار مثبت الآن (التالي: ${state.nextPrayer?.type?.titleAr ?: "الظهر"} · متبقي: ${state.countdownText})",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF10A349)
                                        )
                                    }
                                }
                                Switch(
                                    checked = state.settings.showNextPrayerNotification,
                                    onCheckedChange = viewModel::setShowNextPrayerNotification
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("التكبيرات", style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = "يقتصر التنبيه الصوتي على ٤ تكبيرات فقط",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = state.settings.shortTwoTakbirsOnly,
                                    onCheckedChange = viewModel::setShortTwoTakbirsOnly
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("إيقاف الأذان عند قلب الهاتف", style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = "كتم الأذان تلقائياً عند قلب الشاشة للأسفل (Face Down)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = state.settings.flipToSilenceEnabled,
                                    onCheckedChange = viewModel::setFlipToSilenceEnabled
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("تشغيل الفلاش مع الأذان", style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = "وميض فلاش الكاميرا الخلفية تلقائياً عند دخول وقت الصلاة",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = state.settings.flashWithAdhanEnabled,
                                    onCheckedChange = viewModel::setFlashWithAdhanEnabled
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("تشغيل الاهتزاز (Vibration) مع الأذان", style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = "اهتزاز الهاتف بنمط تنبيهي متكرر طوال صدوح الأذان",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = state.settings.vibrateWithAdhanEnabled,
                                    onCheckedChange = viewModel::setVibrateWithAdhanEnabled
                                )
                            }
                        }
                    }
                }

                // رأس قسم تخصيص صوت المؤذن لكل صلاة + زر معاينة وتعميم موحد
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "تخصيص صوت المؤذن لكل صلاة",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "عند اختيار أي مؤذن يتم تحميله تلقائياً ليعمل بدون إنترنت",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(onClick = { openMuezzinPicker(null, true) }) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("معاينة وتعميم", fontSize = 12.sp)
                            }
                        }
                    }
                }

                // تخصيص صوت المؤذن والضبط اليدوي بالدقائق لكل صلاة
                items(PrayerType.entries.filter { it.isAdhanEligible }, key = { it.name }) { prayer ->
                    val selectedMuezzinId = state.settings.prayerMuezzinIds[prayer] ?: "alafasy_adhan"
                    val selectedVoice = PrayerCatalog.findMuezzinById(selectedMuezzinId)
                    val offset = state.settings.manualOffsetsMinutes[prayer] ?: 0
                    val isPreviewing = state.previewingMuezzinId == selectedVoice.id

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "صلاة ${prayer.titleAr}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { viewModel.adjustManualOffset(prayer, -1) }) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "إنقاص دقيقة")
                                    }
                                    Text(
                                        text = "${if (offset > 0) "+$offset" else offset} د",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    IconButton(onClick = { viewModel.adjustManualOffset(prayer, 1) }) {
                                        Icon(Icons.Rounded.Add, contentDescription = "زيادة دقيقة")
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { openMuezzinPicker(prayer, false) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            val dlStatus = state.muezzinDownloadStates[selectedVoice.id]
                                            val isOfflineReady = selectedVoice.isShortTakbirOnly ||
                                                dlStatus?.phase == MuezzinDownloadPhase.DOWNLOADED
                                            val isDownloading = dlStatus?.phase == MuezzinDownloadPhase.DOWNLOADING
                                            val isFailed = dlStatus?.phase == MuezzinDownloadPhase.FAILED
                                            Text(
                                                text = selectedVoice.nameAr,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = when {
                                                    isOfflineReady -> "✓ محفوظ ويعمل بدون إنترنت"
                                                    isDownloading -> "⏳ جاري التحميل للحفظ أوفلاين (${dlStatus?.progressPercent ?: 0}%)..."
                                                    isFailed -> "تعذر التحميل — اضغط زر التحميل لإعادة المحاولة"
                                                    else -> selectedVoice.descriptionAr
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = when {
                                                    isOfflineReady -> Color(0xFF10A349)
                                                    isDownloading -> MaterialTheme.colorScheme.primary
                                                    isFailed -> MaterialTheme.colorScheme.error
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "معاينة وتغيير",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.ArrowDropDown,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                val rowDlStatus = state.muezzinDownloadStates[selectedVoice.id]
                                val rowDownloading = rowDlStatus?.phase == MuezzinDownloadPhase.DOWNLOADING
                                val rowDownloaded = selectedVoice.isShortTakbirOnly ||
                                    rowDlStatus?.phase == MuezzinDownloadPhase.DOWNLOADED

                                if (!rowDownloaded && !rowDownloading) {
                                    IconButton(
                                        onClick = {
                                            viewModel.downloadMuezzinVoice(
                                                selectedVoice.id,
                                                forceRedownload = true
                                            )
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CloudDownload,
                                            contentDescription = "تحميل للتشغيل بدون إنترنت",
                                            tint = if (rowDlStatus?.phase == MuezzinDownloadPhase.FAILED) {
                                                MaterialTheme.colorScheme.error
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            }
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { viewModel.previewMuezzinVoice(selectedVoice) }
                                ) {
                                    Icon(
                                        imageVector = if (isPreviewing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isPreviewing) "إيقاف المعاينة" else "معاينة الصوت",
                                        tint = if (isPreviewing) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                    )
                                }

                                TextButton(onClick = { viewModel.applyMuezzinToAllPrayers(selectedVoice.id) }) {
                                    Text("تعميم", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ورقة إصلاح مشكلة القبلة ومعايرة المستشعرات
    if (state.showCalibrationSheet) {
        ModalBottomSheet(
            onDismissRequest = viewModel::closeCalibrationSheet,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = viewModel::closeCalibrationSheet) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                    }
                    Text(
                        text = "إصلاح مشكلة القبلة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.size(40.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "قم بتوجيه القبلة للمعايرة",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    TextButton(onClick = viewModel::resetCalibration) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFF16A34A)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إعادة المعايرة", color = Color(0xFF16A34A))
                    }
                }

                Button(
                    onClick = viewModel::tapCalibrate,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10A349)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = "إضغط للمعايرة (${state.calibrationTapCount})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "إختر نوع المعايرة",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    TextButton(onClick = {
                        viewModel.selectQiblaAlgorithm(QiblaCalibrationAlgorithm.STANDARD)
                        viewModel.resetCalibration()
                    }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFF16A34A)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إعادة المعايرة", color = Color(0xFF16A34A))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QiblaCalibrationAlgorithm.entries.forEach { algo ->
                        val isSelected = state.settings.qiblaAlgorithm == algo
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) {
                                Color(0xFF10A349).copy(alpha = 0.08f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) Color(0xFF10A349) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.selectQiblaAlgorithm(algo) }
                        ) {
                            Text(
                                text = algo.titleAr,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color(0xFF10A349) else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 14.dp)
                            )
                        }
                    }
                }

                // ميزان التسوية الحي وكاشف التشويش المغناطيسي والانحراف
                val isLevelOk = abs(state.pitchDegrees) <= 8f && abs(state.rollDegrees) <= 8f
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (state.hasMagneticInterference) {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SpiritLevelBubbleCanvas(
                            pitchDegrees = state.pitchDegrees,
                            rollDegrees = state.rollDegrees,
                            isLevel = isLevelOk
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (state.hasMagneticInterference) {
                                    "تنبيه: تشويش مغناطيسي (${"%.1f".format(state.magneticFieldMicroTesla)} µT)"
                                } else {
                                    "المجال المغناطيسي مستقر (${"%.1f".format(state.magneticFieldMicroTesla)} µT)"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (state.hasMagneticInterference) MaterialTheme.colorScheme.error else Color(0xFF10A349)
                            )
                            Text(
                                text = if (isLevelOk) "ميزان التسوية: الهاتف أفقي متوازن" else "امسك الهاتف أفقياً لدقة أعلى",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "الانحراف المغناطيسي الجغرافي: ${if (state.declinationDegrees >= 0f) "+" else ""}${"%.1f".format(state.declinationDegrees)}°",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // الضبط اليدوي الدقيق (±30°) المحفوظ تلقائياً
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الضبط اليدوي الدقيق (±30°)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${if (state.settings.qiblaManualOffsetDegrees > 0f) "+" else ""}${"%.1f".format(state.settings.qiblaManualOffsetDegrees)}°",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = state.settings.qiblaManualOffsetDegrees.coerceIn(-30f, 30f),
                            onValueChange = { viewModel.setQiblaManualOffset((it * 2f).roundToInt() / 2f) },
                            valueRange = -30f..30f
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.setQiblaManualOffset(state.settings.qiblaManualOffsetDegrees - 0.5f)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("-0.5°")
                            }
                            OutlinedButton(
                                onClick = { viewModel.setQiblaManualOffset(0f) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("تصفير")
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.setQiblaManualOffset(state.settings.qiblaManualOffsetDegrees + 0.5f)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("+0.5°")
                            }
                        }
                    }
                }
            }
        }
    }

    // واجهة اختيار ومعاينة صوت المؤذن المخصصة لكل صلاة
    if (muezzinPickerTarget != null || muezzinPickerApplyAll) {
        val eligiblePrayers = PrayerType.entries.filter { it.isAdhanEligible }
        val filteredMuezzins = state.muezzins.filter { voice ->
            val q = muezzinSearchQuery.trim()
            q.isEmpty() ||
                voice.nameAr.contains(q, ignoreCase = true) ||
                voice.descriptionAr.contains(q, ignoreCase = true)
        }
        val activePrayer = muezzinPickerTarget
        val currentAssignedId = if (muezzinPickerApplyAll || activePrayer == null) {
            val distinctIds = eligiblePrayers.mapNotNull { state.settings.prayerMuezzinIds[it] }.distinct()
            if (distinctIds.size == 1) distinctIds.first() else ""
        } else {
            state.settings.prayerMuezzinIds[activePrayer] ?: "alafasy_adhan"
        }
        val currentTargetVoice = PrayerCatalog.findMuezzinById(currentAssignedId)

        ModalBottomSheet(
            onDismissRequest = closeMuezzinPicker,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "معاينة واختيار صوت المؤذن",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (muezzinPickerApplyAll || activePrayer == null) {
                                "استمع للأصوات ثم اختر صوتاً لتعميمه على جميع الصلوات"
                            } else {
                                "صلاة ${activePrayer.titleAr} — يمكنك الاستماع للمعاينة قبل الاختيار"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = closeMuezzinPicker) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                    }
                }

                // شريط التنقل السريع بين الصلوات أو تعميم الكل
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    eligiblePrayers.forEach { prayerItem ->
                        FilterChip(
                            selected = !muezzinPickerApplyAll && activePrayer == prayerItem,
                            onClick = {
                                muezzinPickerApplyAll = false
                                muezzinPickerTarget = prayerItem
                            },
                            label = { Text(prayerItem.titleAr, fontSize = 12.sp) }
                        )
                    }
                    FilterChip(
                        selected = muezzinPickerApplyAll || activePrayer == null,
                        onClick = {
                            muezzinPickerApplyAll = true
                            muezzinPickerTarget = null
                        },
                        label = { Text("تعميم الكل", fontSize = 12.sp) }
                    )
                }

                // حقل بحث داخل أصوات المؤذنين
                OutlinedTextField(
                    value = muezzinSearchQuery,
                    onValueChange = { muezzinSearchQuery = it },
                    placeholder = { Text("ابحث باسم المؤذن أو البلد...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // قائمة البطاقات المخصصة للأصوات مع زر المعاينة وزر الاختيار
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredMuezzins, key = { it.id }) { voice ->
                        val isSelected = currentAssignedId == voice.id
                        val isPreviewing = state.previewingMuezzinId == voice.id
                        val dlStatus = state.muezzinDownloadStates[voice.id]
                        val isOfflineReady = voice.isShortTakbirOnly ||
                            dlStatus?.phase == MuezzinDownloadPhase.DOWNLOADED
                        val isDownloading = dlStatus?.phase == MuezzinDownloadPhase.DOWNLOADING
                        val isFailed = dlStatus?.phase == MuezzinDownloadPhase.FAILED
                        val sizeKbText = if (!voice.isShortTakbirOnly && (dlStatus?.sizeBytes ?: 0L) > 0L) {
                            " (${((dlStatus?.sizeBytes ?: 0L) / 1024L).coerceAtLeast(1L)} KB)"
                        } else {
                            ""
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isPreviewing -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
                                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isSelected || isPreviewing) 1.5.dp else 1.dp,
                                    color = when {
                                        isPreviewing -> MaterialTheme.colorScheme.error
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                                    },
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = voice.nameAr,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (isSelected) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primary
                                            ) {
                                                Text(
                                                    text = "مختار",
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = when {
                                            isPreviewing -> "🔊 جاري تشغيل المعاينة..."
                                            isDownloading -> "⏳ جاري التحميل أوفلاين (${dlStatus?.progressPercent ?: 0}%)..."
                                            isOfflineReady -> "✓ محفوظ ويعمل بدون إنترنت$sizeKbText"
                                            isFailed -> "تعذر التحميل — اضغط تحميل لإعادة المحاولة"
                                            else -> voice.descriptionAr
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when {
                                            isPreviewing -> MaterialTheme.colorScheme.error
                                            isDownloading -> MaterialTheme.colorScheme.primary
                                            isOfflineReady -> Color(0xFF10A349)
                                            isFailed -> MaterialTheme.colorScheme.error
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // حالة التحميل أو زر تحميل/إعادة المحاولة للأوفلاين
                                if (isDownloading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else if (!isOfflineReady) {
                                    IconButton(
                                        onClick = {
                                            viewModel.downloadMuezzinVoice(
                                                voice.id,
                                                forceRedownload = true
                                            )
                                        },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CloudDownload,
                                            contentDescription = "تحميل للتشغيل بدون إنترنت",
                                            tint = if (isFailed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                // زر المعاينة والاستماع قبل الاختيار
                                FilledTonalIconButton(
                                    onClick = { viewModel.previewMuezzinVoice(voice) },
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = if (isPreviewing) {
                                            MaterialTheme.colorScheme.errorContainer
                                        } else {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        }
                                    )
                                ) {
                                    Icon(
                                        imageVector = if (isPreviewing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isPreviewing) "إيقاف المعاينة" else "استماع للمعاينة",
                                        tint = if (isPreviewing) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        }
                                    )
                                }

                                // زر تأكيد الاختيار (ويبدأ التحميل التلقائي مباشرة)
                                if (isSelected) {
                                    Button(
                                        onClick = {
                                            if (muezzinPickerApplyAll || activePrayer == null) {
                                                viewModel.applyMuezzinToAllPrayers(voice.id)
                                            } else {
                                                viewModel.setMuezzinForPrayer(activePrayer, voice.id)
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("مُختار", fontSize = 12.sp)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = {
                                            if (muezzinPickerApplyAll || activePrayer == null) {
                                                viewModel.applyMuezzinToAllPrayers(voice.id)
                                            } else {
                                                viewModel.setMuezzinForPrayer(activePrayer, voice.id)
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = if (muezzinPickerApplyAll || activePrayer == null) "تعميم" else "اختيار",
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!muezzinPickerApplyAll && activePrayer != null) {
                        OutlinedButton(
                            onClick = { viewModel.applyMuezzinToAllPrayers(currentTargetVoice.id) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "تعميم (${currentTargetVoice.nameAr}) على الكل",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    Button(onClick = closeMuezzinPicker) {
                        Text("تم")
                    }
                }
            }
        }
    }
}

private fun advanceUnwrappedAngle(prevUnwrapped: Float, targetDeg: Float): Float {
    val normTarget = ((targetDeg % 360f) + 360f) % 360f
    val normPrev = ((prevUnwrapped % 360f) + 360f) % 360f
    var delta = normTarget - normPrev
    if (delta > 180f) delta -= 360f
    if (delta < -180f) delta += 360f
    return prevUnwrapped + delta
}

@Composable
private fun SpiritLevelBubbleCanvas(
    pitchDegrees: Float,
    rollDegrees: Float,
    isLevel: Boolean,
    sizeDp: Int = 52
) {
    val normX = (rollDegrees / 25f).coerceIn(-1f, 1f)
    val normY = (pitchDegrees / 25f).coerceIn(-1f, 1f)
    val bubbleColor = if (isLevel) Color(0xFF10A349) else Color(0xFFD97706)
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val r = size.minDimension / 2f
        val cx = size.width / 2f
        val cy = size.height / 2f
        drawCircle(
            color = bubbleColor.copy(alpha = 0.14f),
            radius = r - 2f
        )
        drawCircle(
            color = bubbleColor.copy(alpha = 0.55f),
            radius = r - 2f,
            style = Stroke(width = 2.5f)
        )
        drawCircle(
            color = bubbleColor.copy(alpha = 0.45f),
            radius = r * 0.36f,
            style = Stroke(width = 1.8f)
        )
        drawCircle(
            color = bubbleColor,
            radius = r * 0.24f,
            center = Offset(cx + normX * (r * 0.52f), cy + normY * (r * 0.52f))
        )
    }
}

@Composable
private fun QiblaCompassCard(
    cityNameAr: String,
    qiblaBearing: Float,
    distanceKm: Double,
    azimuth: Float,
    declinationDegrees: Float,
    pitchDegrees: Float,
    rollDegrees: Float,
    manualOffsetDegrees: Float,
    needleRotation: Float,
    isAligned: Boolean,
    hasSensor: Boolean,
    isSimulated: Boolean,
    isAutoSweep: Boolean,
    accuracyLabel: String,
    sensorSourceLabel: String,
    magneticFieldMicroTesla: Float,
    hasMagneticInterference: Boolean,
    selectedAlgorithm: QiblaCalibrationAlgorithm,
    onToggleSimulation: (Boolean) -> Unit,
    onToggleAutoSweep: (Boolean) -> Unit,
    onSimulatedAzimuthChange: (Float) -> Unit,
    onOpenCalibration: () -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outline
    val alignedColor = Color(0xFF10A349)

    // منع التفاف قرص البوصلة العكسي عند عبور زاوية الشمال 360° <-> 0°
    var unwrappedDialTarget by remember { mutableFloatStateOf(-azimuth) }
    var unwrappedNeedleTarget by remember { mutableFloatStateOf(needleRotation) }
    LaunchedEffect(azimuth, needleRotation) {
        unwrappedDialTarget = advanceUnwrappedAngle(unwrappedDialTarget, -azimuth)
        unwrappedNeedleTarget = advanceUnwrappedAngle(unwrappedNeedleTarget, needleRotation)
    }
    val smoothDialDeg by animateFloatAsState(
        targetValue = unwrappedDialTarget,
        animationSpec = tween(durationMillis = 120),
        label = "qiblaDialRotation"
    )
    val smoothNeedleDeg by animateFloatAsState(
        targetValue = unwrappedNeedleTarget,
        animationSpec = tween(durationMillis = 120),
        label = "qiblaNeedleRotation"
    )
    val isLevelFlat = abs(pitchDegrees) <= 8f && abs(rollDegrees) <= 8f

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // بطاقة مسار القبلة والمسافة إلى مكة المكرمة
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    RoundedCornerShape(16.dp)
                )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$cityNameAr → الكعبة المشرفة",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = accuracyLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (hasMagneticInterference) MaterialTheme.colorScheme.error else alignedColor
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "$sensorSourceLabel · المجال: ${"%.1f".format(magneticFieldMicroTesla)} µT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                ) {
                    drawLine(
                        color = alignedColor,
                        start = Offset(24f, size.height / 2f),
                        end = Offset(size.width - 24f, size.height / 2f),
                        strokeWidth = 6f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                    )
                    drawCircle(color = alignedColor, radius = 10f, center = Offset(24f, size.height / 2f))
                    drawCircle(color = Color(0xFFD97706), radius = 12f, center = Offset(size.width - 24f, size.height / 2f))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${qiblaBearing.roundToInt()}°",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${"%.1f".format(distanceKm)} كم",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // البوصلة الدائرية
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                    RoundedCornerShape(16.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isAligned) "أنت متجه نحو القبلة الشريفة" else "وجّه أعلى الهاتف نحو المؤشر الأخضر",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isAligned) alignedColor else MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "اتجاه الهاتف: ${azimuth.roundToInt()}° · الانحراف: ${if (declinationDegrees >= 0f) "+" else ""}${"%.1f".format(declinationDegrees)}°" +
                        if (manualOffsetDegrees != 0f) " · يدوي: ${if (manualOffsetDegrees > 0f) "+" else ""}${"%.1f".format(manualOffsetDegrees)}°" else "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                // شريط مصغر لميزان التسوية وحالة التشويش
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SpiritLevelBubbleCanvas(
                            pitchDegrees = pitchDegrees,
                            rollDegrees = rollDegrees,
                            isLevel = isLevelFlat,
                            sizeDp = 34
                        )
                        Text(
                            text = if (isLevelFlat) "ميزان التسوية: متوازن" else "وازن الهاتف أفقياً",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isLevelFlat) alignedColor else Color(0xFFD97706)
                        )
                    }
                    Text(
                        text = "${"%.0f".format(magneticFieldMicroTesla)} µT",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (hasMagneticInterference) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .size(250.dp)
                        .pointerInput(qiblaBearing) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val angleDeg = Math.toDegrees(
                                    atan2(
                                        (change.position.x - cx).toDouble(),
                                        (-(change.position.y - cy)).toDouble()
                                    )
                                ).toFloat()
                                val targetHeading = ((qiblaBearing - angleDeg) + 720f) % 360f
                                onSimulatedAzimuthChange(targetHeading)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val mutedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    val goldColor = Color(0xFFD97706)
                    val kaabaBlack = Color(0xFF1E293B)

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // الإطار المعدني الخارجي للبوصلة
                        drawCircle(
                            color = if (isAligned) alignedColor else goldColor.copy(alpha = 0.55f),
                            radius = radius - 4f,
                            style = Stroke(width = 7f)
                        )
                        drawCircle(
                            color = if (isAligned) alignedColor.copy(alpha = 0.12f) else outlineColor.copy(alpha = 0.08f),
                            radius = radius - 14f
                        )

                        // تدريجات 360 درجة الدوارة مع الشمال الحقيقي (بزاوية متصلة مانعة للالتفاف العكسي)
                        rotate(degrees = smoothDialDeg, pivot = center) {
                            for (deg in 0 until 360 step 5) {
                                val isMajor = deg % 30 == 0
                                val isCardinal = deg % 90 == 0
                                val tickLen = when {
                                    isCardinal -> 18f
                                    isMajor -> 12f
                                    else -> 6f
                                }
                                val angleRad = Math.toRadians((deg - 90).toDouble())
                                val outerR = radius - 16f
                                val innerR = outerR - tickLen
                                val start = Offset(
                                    x = center.x + (kotlin.math.cos(angleRad) * innerR).toFloat(),
                                    y = center.y + (kotlin.math.sin(angleRad) * innerR).toFloat()
                                )
                                val end = Offset(
                                    x = center.x + (kotlin.math.cos(angleRad) * outerR).toFloat(),
                                    y = center.y + (kotlin.math.sin(angleRad) * outerR).toFloat()
                                )
                                drawLine(
                                    color = if (deg == 0) Color(0xFFDC2626) else if (isMajor) goldColor else mutedTextColor.copy(alpha = 0.45f),
                                    start = start,
                                    end = end,
                                    strokeWidth = if (isCardinal) 4f else if (isMajor) 2.5f else 1.5f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        // زخرفة نجمة إسلامية ثمانية خفيفة في المركز
                        val innerStarR = radius * 0.42f
                        for (rot in listOf(0f, 45f)) {
                            rotate(degrees = rot + smoothDialDeg, pivot = center) {
                                drawRect(
                                    color = goldColor.copy(alpha = 0.18f),
                                    topLeft = Offset(center.x - innerStarR, center.y - innerStarR),
                                    size = Size(innerStarR * 2f, innerStarR * 2f),
                                    style = Stroke(width = 2f)
                                )
                            }
                        }

                        // مؤشر أعلى الهاتف الثابت
                        val phoneTopArrow = Path().apply {
                            moveTo(center.x, center.y - radius + 1f)
                            lineTo(center.x - 9f, center.y - radius + 15f)
                            lineTo(center.x + 9f, center.y - radius + 15f)
                            close()
                        }
                        drawPath(phoneTopArrow, color = if (isAligned) alignedColor else goldColor)

                        // عقرب القبلة الدوار مع مجسم الكعبة المشرفة في الرأس
                        rotate(degrees = smoothNeedleDeg, pivot = center) {
                            val tipY = center.y - radius + 44f
                            val needlePath = Path().apply {
                                moveTo(center.x, tipY)
                                lineTo(center.x - 14f, center.y)
                                lineTo(center.x, center.y - 12f)
                                lineTo(center.x + 14f, center.y)
                                close()
                            }
                            drawPath(
                                path = needlePath,
                                color = if (isAligned) alignedColor else primaryColor
                            )

                            // ذيل المؤشر المعاكس
                            drawLine(
                                color = mutedTextColor.copy(alpha = 0.4f),
                                start = center,
                                end = Offset(center.x, center.y + radius * 0.45f),
                                strokeWidth = 4f,
                                cap = StrokeCap.Round
                            )

                            // أيقونة الكعبة المشرفة الذهبية عند اتجاه القبلة
                            val kaabaSize = 24f
                            val kaabaTop = center.y - radius + 18f
                            drawRoundRect(
                                color = kaabaBlack,
                                topLeft = Offset(center.x - kaabaSize / 2f, kaabaTop),
                                size = Size(kaabaSize, kaabaSize),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                            drawRect(
                                color = goldColor,
                                topLeft = Offset(center.x - kaabaSize / 2f, kaabaTop + 6f),
                                size = Size(kaabaSize, 4f)
                            )
                        }

                        drawCircle(
                            color = if (isAligned) alignedColor else goldColor,
                            radius = 12f,
                            center = center
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 5f,
                            center = center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // تحكم محاكاة SensorManager للتحقق من اتجاه القبلة على المحاكي والأجهزة
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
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
                            Text(
                                text = "محاكاة SensorManager للبوصلة",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Switch(
                                checked = isSimulated,
                                onCheckedChange = onToggleSimulation
                            )
                        }

                        if (isSimulated || !hasSensor) {
                            Slider(
                                value = azimuth.coerceIn(0f, 359f),
                                onValueChange = onSimulatedAzimuthChange,
                                valueRange = 0f..359f
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onSimulatedAzimuthChange(qiblaBearing) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("محاذاة نحو القبلة", fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = { onToggleAutoSweep(!isAutoSweep) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        if (isAutoSweep) "إيقاف الدوران" else "دوران تلقائي",
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onOpenCalibration,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("إصلاح مشكلة القبلة ومعايرة البوصلة")
                }

                if (!hasSensor) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "لا يتوفر مستشعر مغناطيسي عتادي؛ تم تفعيل محاكاة SensorManager تلقائياً (زاوية القبلة: ${qiblaBearing.roundToInt()}°).",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
