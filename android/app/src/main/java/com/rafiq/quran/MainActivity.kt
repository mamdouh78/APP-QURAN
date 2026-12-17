package com.rafiq.quran

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafiq.quran.adhkar.AdhkarReminderReceiver
import com.rafiq.quran.data.preferences.AppPreferencesDataStore
import com.rafiq.quran.data.preferences.PrayerPreferencesDataStore
import com.rafiq.quran.prayer.AdhanPlaybackService
import com.rafiq.quran.prayer.AdhanRuntimeState
import com.rafiq.quran.prayer.AdhanScheduler
import com.rafiq.quran.prayer.NextPrayerNotificationService
import com.rafiq.quran.sensors.AmbientLightMonitor
import com.rafiq.quran.sensors.AmbientLightReading
import com.rafiq.quran.ui.navigation.RafiqNavHost
import com.rafiq.quran.ui.theme.RafiqTheme
import com.rafiq.quran.update.AppUpdateChecker
import com.rafiq.quran.update.UpdateInfo
import com.rafiq.quran.update.UpdateInstallResult
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferencesDataStore: AppPreferencesDataStore

    @Inject
    lateinit var prayerPreferences: PrayerPreferencesDataStore

    @Inject
    lateinit var adhanScheduler: AdhanScheduler

    @Inject
    lateinit var ambientLightMonitor: AmbientLightMonitor

    private var pendingNavTargetState = mutableStateOf<String?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingNavTargetState.value = intent.getStringExtra(AdhkarReminderReceiver.EXTRA_NAV_TARGET)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC
        enableEdgeToEdge()
        pendingNavTargetState.value = intent?.getStringExtra(AdhkarReminderReceiver.EXTRA_NAV_TARGET)

        val neededPermissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                neededPermissions.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            neededPermissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
            neededPermissions.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        if (neededPermissions.isNotEmpty()) {
            requestPermissions(neededPermissions.toTypedArray(), 3107)
        }

        setContent {
            val userPrefs by preferencesDataStore.userPreferencesFlow.collectAsStateWithLifecycle(
                initialValue = AppPreferencesDataStore.DEFAULT_PREFERENCES
            )
            val ambientReading by ambientLightMonitor.observeAmbientLux()
                .collectAsStateWithLifecycle(initialValue = AmbientLightReading())
            val activeAdhan by AdhanRuntimeState.activeAlert.collectAsStateWithLifecycle()

            var autoNightActive by remember { mutableStateOf(false) }
            var availableUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
            var isDownloadingUpdate by remember { mutableStateOf(false) }
            var updateProgress by remember { mutableIntStateOf(0) }
            var updateErrorMsg by remember { mutableStateOf<String?>(null) }
            val coroutineScope = rememberCoroutineScope()

            LaunchedEffect(Unit) {
                availableUpdate = AppUpdateChecker.checkForUpdates(BuildConfig.VERSION_CODE)
            }

            LaunchedEffect(Unit) {
                prayerPreferences.prayerSettingsFlow
                    .distinctUntilChanged { old, new ->
                        old.latitude == new.latitude &&
                            old.longitude == new.longitude &&
                            old.cityNameAr == new.cityNameAr &&
                            old.calculationMethod == new.calculationMethod &&
                            old.manualOffsetsMinutes == new.manualOffsetsMinutes &&
                            old.enabledPrayers == new.enabledPrayers &&
                            old.prayerMuezzinIds == new.prayerMuezzinIds &&
                            old.shortTwoTakbirsOnly == new.shortTwoTakbirsOnly &&
                            old.flipToSilenceEnabled == new.flipToSilenceEnabled &&
                            old.flashWithAdhanEnabled == new.flashWithAdhanEnabled &&
                            old.vibrateWithAdhanEnabled == new.vibrateWithAdhanEnabled &&
                            old.showNextPrayerNotification == new.showNextPrayerNotification
                    }
                    .collect { settings ->
                        adhanScheduler.scheduleNextPrayer(settings)
                        NextPrayerNotificationService.refresh(
                            context = this@MainActivity,
                            enabled = settings.showNextPrayerNotification,
                            settings = settings
                        )
                    }
            }

            LaunchedEffect(userPrefs.autoNightModeEnabled, ambientReading.lux, userPrefs.autoNightLuxThreshold) {
                if (!userPrefs.autoNightModeEnabled || !ambientReading.hasSensor) {
                    autoNightActive = false
                } else {
                    val threshold = userPrefs.autoNightLuxThreshold
                    if (!autoNightActive && ambientReading.lux <= threshold) {
                        autoNightActive = true
                    } else if (autoNightActive && ambientReading.lux >= threshold + 15f) {
                        autoNightActive = false
                    }
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                RafiqTheme(
                    themeMode = userPrefs.themeMode,
                    colorTheme = userPrefs.colorTheme,
                    fontScale = userPrefs.fontScale,
                    fontChoice = userPrefs.fontChoice,
                    autoNightDarkOverride = autoNightActive
                ) {
                    val pendingNavTarget by pendingNavTargetState

                    Box(modifier = Modifier.fillMaxSize()) {
                        RafiqNavHost(
                            pendingNavTarget = pendingNavTarget,
                            onPendingNavTargetConsumed = { pendingNavTargetState.value = null }
                        )

                        // إشعار الأذان المنفرد عند بقاء التطبيق مفتوحاً — يغلق الأذان فقط عند الضغط ولا يغلق التطبيق
                        AnimatedVisibility(
                            visible = activeAdhan != null,
                            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            activeAdhan?.let { adhan ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color(0xFF062E2B),
                                    contentColor = Color.White,
                                    tonalElevation = 8.dp,
                                    shadowElevation = 12.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.VolumeUp,
                                                contentDescription = null,
                                                tint = Color(0xFF5EEAD4),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "حان الآن موعد أذان ${adhan.prayerName} · ${adhan.prayerTimeText}",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = if (adhan.isAudioPlaying) {
                                                        "المؤذن: ${adhan.muezzinName} · الأذان يصدح الآن"
                                                    } else {
                                                        "المؤذن: ${adhan.muezzinName} · بانتظار الضغط على إغلاق الأذان"
                                                    },
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF99F6E4)
                                                )
                                            }
                                        }

                                        Text(
                                            text = "«اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلَاةِ الْقَائِمَةِ آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ»",
                                            fontSize = 11.sp,
                                            color = Color(0xFFE2E8F0)
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (!adhan.isAudioPlaying) {
                                                OutlinedButton(
                                                    onClick = { AdhanPlaybackService.replay(this@MainActivity) },
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Replay,
                                                        contentDescription = null,
                                                        tint = Color(0xFF5EEAD4),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.size(4.dp))
                                                    Text(
                                                        text = "إعادة الأذان",
                                                        fontSize = 12.sp,
                                                        color = Color(0xFF5EEAD4)
                                                    )
                                                }
                                            }

                                            Button(
                                                onClick = {
                                                    // يخرج من الأذان فقط ويُبقي التطبيق مفتوحاً كما هو
                                                    AdhanPlaybackService.stop(this@MainActivity)
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFF0F766E),
                                                    contentColor = Color.White
                                                )
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.NotificationsOff,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.size(6.dp))
                                                Text(
                                                    text = "إغلاق الأذان",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        availableUpdate?.let { update ->
                            AlertDialog(
                                onDismissRequest = {
                                    if (!isDownloadingUpdate) {
                                        availableUpdate = null
                                        updateErrorMsg = null
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.SystemUpdate,
                                        contentDescription = null,
                                        tint = Color(0xFF0F766E)
                                    )
                                },
                                title = {
                                    Text(
                                        text = "يتوفر تحديث جديد (${update.latestVersionName})",
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(text = update.releaseNotes, fontSize = 13.sp)
                                        Text(
                                            text = if (BuildConfig.IS_BETA) {
                                                "يتوفر إصدار جديد جاهز للتنزيل والتثبيت مباشرة من النسخة التجريبية."
                                            } else {
                                                "سيتم تثبيت التحديث مباشرة فوق التطبيق الحالي مع الحفاظ على العلامات المرجعية وخطط الختمة."
                                            },
                                            fontSize = 12.sp,
                                            color = Color(0xFF0F766E)
                                        )
                                        if (isDownloadingUpdate) {
                                            LinearProgressIndicator(
                                                progress = { (updateProgress / 100f).coerceIn(0f, 1f) },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Text(
                                                text = "جاري تنزيل التحديث: $updateProgress%",
                                                fontSize = 12.sp
                                            )
                                        }
                                        updateErrorMsg?.let { err ->
                                            Text(
                                                text = err,
                                                fontSize = 12.sp,
                                                color = Color(0xFFDC2626)
                                            )
                                        }
                                    }
                                },
                                confirmButton = {
                                    Button(
                                        enabled = !isDownloadingUpdate,
                                        onClick = {
                                            updateErrorMsg = null
                                            isDownloadingUpdate = true
                                            updateProgress = 0
                                            coroutineScope.launch {
                                                val result = AppUpdateChecker.downloadAndInstall(
                                                    context = this@MainActivity,
                                                    downloadUrl = update.downloadUrl,
                                                    expectedVersionCode = update.latestVersionCode,
                                                    onProgress = { pct -> updateProgress = pct }
                                                )
                                                isDownloadingUpdate = false
                                                when (result) {
                                                    UpdateInstallResult.InstallerLaunched,
                                                    UpdateInstallResult.OpenedInBrowser -> {
                                                        availableUpdate = null
                                                    }
                                                    UpdateInstallResult.PermissionRequired -> {
                                                        updateErrorMsg = "فعّل خيار «السماح بتثبيت التطبيقات من هذا المصدر» ثم اضغط تحديث الآن مرة أخرى."
                                                    }
                                                    is UpdateInstallResult.Error -> {
                                                        updateErrorMsg = result.message
                                                    }
                                                }
                                            }
                                        }
                                    ) {
                                        Text(if (isDownloadingUpdate) "جاري التنزيل..." else "تحديث وتثبيت الآن")
                                    }
                                },
                                dismissButton = {
                                    if (!isDownloadingUpdate) {
                                        TextButton(onClick = { availableUpdate = null }) {
                                            Text("لاحقاً")
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
