package com.rafiq.quran.prayer

import android.app.KeyguardManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.OptIn
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.rafiq.quran.R
import com.rafiq.quran.RafiqApplication
import com.rafiq.quran.audio.AudioBoostController
import com.rafiq.quran.sensors.FaceDownSensorDetector
import com.rafiq.quran.ui.prayer.AdhanAlertActivity
import java.io.File

/**
 * خدمة تشغيل الأذان بالخلفية:
 * 1) تضمن صدور صوت المؤذن بأقصى وضوح وتضخيم في جميع الأحوال عبر 3 مستويات: الملف المحفوظ محلياً -> البث المباشر مع مهلة 3.5 ث -> صوت أذان مكة المدمج (R.raw.adhan_makkah) ثم نغمة التنبيه.
 * 2) تستخدم قناة USAGE_ALARM مع تعلية +24 dB ومحدد قمم رقمي لضمان صدور الصوت بأعلى مستوى بدون تشويش.
 * 3) تشغّل وميض فلاش الكاميرا الخلفية والاهتزاز المتكرر (Vibration) أثناء الأذان حسب تفضيلات المستخدم، وتوقفهما فوراً عند كتم الصوت أو الإغلاق.
 * 4) لا تُغلق شاشة الأذان أو الإشعار تلقائياً بعد انتهاء الأذان — تبقى مفتوحة حتى يضغط المستخدم «إغلاق الأذان».
 */
class AdhanPlaybackService : Service() {

    private var player: ExoPlayer? = null
    private var rawMediaPlayer: MediaPlayer? = null
    private var backupRingtone: Ringtone? = null
    private val audioBoostController = AudioBoostController(AudioBoostController.ADHAN_BOOST_GAIN_MB)
    private var audioWakeLock: PowerManager.WakeLock? = null
    private var faceDownDetector: FaceDownSensorDetector? = null
    private var shortTakbirStopRunnable: Runnable? = null
    private var streamWatchdogRunnable: Runnable? = null
    private var flashBlinkRunnable: Runnable? = null
    private var alertAutoStopRunnable: Runnable? = null
    private val mainHandler by lazy { Handler(mainLooper) }
    private var unlockReceiverRegistered = false

    private var torchCameraId: String? = null
    private var torchIsOn: Boolean = false
    private var isFlashLoopRunning: Boolean = false

    private var currentPrayerName: String = "الصلاة"
    private var currentPrayerTimeText: String = ""
    private var currentMuezzinName: String = "المؤذن"
    private var currentAudioUrl: String? = null
    private var currentShortTakbirs: Boolean = false
    private var currentFlipToSilence: Boolean = true
    private var currentFlashWithAdhan: Boolean = true
    private var currentVibrateWithAdhan: Boolean = true
    private var userManuallySilenced: Boolean = false
    private var isAdhanSessionActive: Boolean = false

    private val screenUnlockReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            if (!isAdhanSessionActive || userManuallySilenced) return
            if (action == Intent.ACTION_USER_PRESENT || action == Intent.ACTION_SCREEN_ON) {
                val active = AdhanRuntimeState.activeAlert.value
                if (active != null && !active.isAudioPlaying) {
                    startAudio(currentAudioUrl, currentShortTakbirs)
                    startFlashAndVibrationAlerts()
                }
                if (active != null && active.fromLockScreen && !RafiqApplication.isMainActivityResumed) {
                    launchAdhanScreen()
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        registerScreenUnlockReceiver()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_ADHAN -> {
                stopAdhanAndSelf()
                return START_NOT_STICKY
            }
            ACTION_REPLAY_ADHAN -> {
                if (isAdhanSessionActive) {
                    userManuallySilenced = false
                    startAudio(currentAudioUrl, currentShortTakbirs)
                    startFlashAndVibrationAlerts()
                }
                return START_STICKY
            }
            ACTION_SILENCE_AUDIO_ONLY -> {
                silenceAudioKeepAlertOpen()
                return START_STICKY
            }
        }

        val prayerName = intent?.getStringExtra(AdhanScheduler.EXTRA_PRAYER_NAME) ?: "الصلاة"
        val prayerTimeText = intent?.getStringExtra(AdhanScheduler.EXTRA_PRAYER_TIME_TEXT) ?: ""
        val muezzinName = intent?.getStringExtra(AdhanScheduler.EXTRA_MUEZZIN_NAME) ?: "المؤذن"
        val audioUrl = intent?.getStringExtra(AdhanScheduler.EXTRA_AUDIO_URL)
        val shortTakbirs = intent?.getBooleanExtra(AdhanScheduler.EXTRA_SHORT_TAKBIRS, false) ?: false
        val flipToSilence = intent?.getBooleanExtra(AdhanScheduler.EXTRA_FLIP_TO_SILENCE, true) ?: true
        val flashWithAdhan = intent?.getBooleanExtra(AdhanScheduler.EXTRA_FLASH_WITH_ADHAN, true) ?: true
        val vibrateWithAdhan = intent?.getBooleanExtra(AdhanScheduler.EXTRA_VIBRATE_WITH_ADHAN, true) ?: true
        val forceFullScreen = intent?.getBooleanExtra(EXTRA_FORCE_FULLSCREEN_ACTIVITY, false) ?: false

        currentPrayerName = prayerName
        currentPrayerTimeText = prayerTimeText
        currentMuezzinName = muezzinName
        currentAudioUrl = audioUrl
        currentShortTakbirs = shortTakbirs
        currentFlipToSilence = flipToSilence
        currentFlashWithAdhan = flashWithAdhan
        currentVibrateWithAdhan = vibrateWithAdhan
        userManuallySilenced = false
        isAdhanSessionActive = true

        val keyguardManager = getSystemService(KeyguardManager::class.java)
        val powerManager = getSystemService(PowerManager::class.java)
        val isPhoneLockedOrScreenOff = (keyguardManager?.isKeyguardLocked == true) ||
            (powerManager?.isInteractive == false)
        val isAppOpenInForeground = RafiqApplication.isMainActivityResumed && !isPhoneLockedOrScreenOff
        val shouldOpenLockscreenActivity = forceFullScreen || !isAppOpenInForeground

        ensureNotificationChannel()

        val fullScreenIntent = buildAdhanActivityIntent()
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            4001,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AdhanPlaybackService::class.java).apply {
            action = ACTION_STOP_ADHAN
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            4002,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val subtitle = if (shortTakbirs) {
            "تكبيرتين فقط · $prayerTimeText"
        } else {
            "$muezzinName · $prayerTimeText"
        }

        val builder = NotificationCompat.Builder(this, ADHAN_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_rafiq)
            .setContentTitle("حان الآن موعد أذان $prayerName")
            .setContentText(subtitle)
            .setSubText("إشعار الأذان المنفرد · اضغط «إغلاق الأذان» للإنهاء")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "$subtitle\nاللهم رب هذه الدعوة التامة والصلاة القائمة آت محمداً الوسيلة والفضيلة."
                )
            )
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setDefaults(NotificationCompat.DEFAULT_VIBRATE or NotificationCompat.DEFAULT_LIGHTS)
            .setOngoing(true)
            .setAutoCancel(false)
            .addAction(0, "فتح شاشة الأذان", fullScreenPendingIntent)
            .addAction(0, "إغلاق الأذان", stopPendingIntent)

        NotificationAssets.decodeNotificationLargeIcon(this)?.let { bmp ->
            builder.setLargeIcon(bmp)
        }

        if (shouldOpenLockscreenActivity) {
            builder
                .setContentIntent(fullScreenPendingIntent)
                .setFullScreenIntent(fullScreenPendingIntent, true)
        }

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    builder.build(),
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(NOTIFICATION_ID, builder.build())
            }
        }

        AdhanRuntimeState.setActive(
            ActiveAdhanAlert(
                prayerName = prayerName,
                prayerTimeText = prayerTimeText,
                muezzinName = muezzinName,
                audioUrl = audioUrl,
                shortTakbirs = shortTakbirs,
                flipToSilence = flipToSilence,
                flashWithAdhan = flashWithAdhan,
                vibrateWithAdhan = vibrateWithAdhan,
                isAudioPlaying = true,
                isAudioSilenced = false,
                fromLockScreen = shouldOpenLockscreenActivity
            )
        )

        if (shouldOpenLockscreenActivity) {
            wakeScreenBriefly()
            launchAdhanScreen()
        }

        acquirePlaybackWakeLock()
        startAudio(audioUrl, shortTakbirs)
        startFlashAndVibrationAlerts()

        if (flipToSilence) {
            faceDownDetector?.stop()
            faceDownDetector = FaceDownSensorDetector(this) {
                silenceAudioKeepAlertOpen()
            }.also { it.start() }
        }

        return START_STICKY
    }

    private fun getAppVibrator(): Vibrator? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Vibrator::class.java)
            }
        }.getOrNull()
    }

    private fun resolveTorchCameraId(): String? {
        torchCameraId?.let { return it }
        val cameraManager = runCatching { getSystemService(CameraManager::class.java) }.getOrNull() ?: return null
        val candidates = runCatching { cameraManager.cameraIdList }.getOrNull() ?: return null

        var fallbackFlashId: String? = null
        for (id in candidates) {
            val chars = runCatching { cameraManager.getCameraCharacteristics(id) }.getOrNull() ?: continue
            val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            if (!hasFlash) continue
            val lensFacing = chars.get(CameraCharacteristics.LENS_FACING)
            if (lensFacing == CameraCharacteristics.LENS_FACING_BACK) {
                torchCameraId = id
                return id
            }
            if (fallbackFlashId == null) {
                fallbackFlashId = id
            }
        }
        torchCameraId = fallbackFlashId
        return fallbackFlashId
    }

    private fun startFlashAndVibrationAlerts() {
        stopFlashAndVibrationAlerts()
        if (!isAdhanSessionActive || userManuallySilenced) return

        if (currentVibrateWithAdhan) {
            startAdhanVibration()
        }
        if (currentFlashWithAdhan) {
            startFlashBlinking()
        }

        if (currentVibrateWithAdhan || currentFlashWithAdhan) {
            val cutoff = Runnable {
                stopFlashAndVibrationAlerts()
            }
            alertAutoStopRunnable = cutoff
            mainHandler.postDelayed(cutoff, 90_000L)
        }
    }

    private fun startAdhanVibration() {
        runCatching {
            val vibrator = getAppVibrator() ?: return
            if (!vibrator.hasVibrator()) return
            val pattern = longArrayOf(0L, 650L, 350L, 650L, 450L)
            val effect = VibrationEffect.createWaveform(pattern, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val attrs = VibrationAttributes.Builder()
                    .setUsage(VibrationAttributes.USAGE_ALARM)
                    .build()
                vibrator.vibrate(effect, attrs)
            } else {
                @Suppress("DEPRECATION")
                val audioAttrs = android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                @Suppress("DEPRECATION")
                vibrator.vibrate(effect, audioAttrs)
            }
        }
    }

    private fun startFlashBlinking() {
        val cameraId = resolveTorchCameraId() ?: return
        val cameraManager = runCatching { getSystemService(CameraManager::class.java) }.getOrNull() ?: return
        isFlashLoopRunning = true
        torchIsOn = false

        val blinkTask = object : Runnable {
            override fun run() {
                if (!isFlashLoopRunning || !isAdhanSessionActive || userManuallySilenced) {
                    setTorchSafely(cameraManager, cameraId, false)
                    return
                }
                torchIsOn = !torchIsOn
                val ok = setTorchSafely(cameraManager, cameraId, torchIsOn)
                if (!ok) {
                    isFlashLoopRunning = false
                    torchIsOn = false
                    return
                }
                mainHandler.postDelayed(this, 420L)
            }
        }
        flashBlinkRunnable = blinkTask
        mainHandler.post(blinkTask)
    }

    private fun setTorchSafely(cameraManager: CameraManager, cameraId: String, enabled: Boolean): Boolean {
        return runCatching {
            cameraManager.setTorchMode(cameraId, enabled)
            true
        }.getOrDefault(false)
    }

    private fun stopFlashAndVibrationAlerts() {
        alertAutoStopRunnable?.let { mainHandler.removeCallbacks(it) }
        alertAutoStopRunnable = null
        flashBlinkRunnable?.let { mainHandler.removeCallbacks(it) }
        flashBlinkRunnable = null
        isFlashLoopRunning = false

        runCatching {
            val camId = torchCameraId
            if (camId != null && torchIsOn) {
                val cm = getSystemService(CameraManager::class.java)
                cm?.setTorchMode(camId, false)
            }
        }
        torchIsOn = false

        runCatching {
            getAppVibrator()?.cancel()
        }
    }

    private fun acquirePlaybackWakeLock() {
        runCatching {
            if (audioWakeLock?.isHeld == true) return
            val pm = getSystemService(PowerManager::class.java) ?: return
            audioWakeLock = pm.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "RafiqQuran::AdhanAudioWakeLock"
            ).apply {
                setReferenceCounted(false)
                acquire(4 * 60_000L)
            }
        }
    }

    private fun releasePlaybackWakeLock() {
        runCatching {
            if (audioWakeLock?.isHeld == true) {
                audioWakeLock?.release()
            }
        }
        audioWakeLock = null
    }

    private fun buildAdhanActivityIntent(): Intent {
        return Intent(this, AdhanAlertActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
            putExtra(AdhanScheduler.EXTRA_PRAYER_NAME, currentPrayerName)
            putExtra(AdhanScheduler.EXTRA_PRAYER_TIME_TEXT, currentPrayerTimeText)
            putExtra(AdhanScheduler.EXTRA_MUEZZIN_NAME, currentMuezzinName)
            putExtra(AdhanScheduler.EXTRA_FLIP_TO_SILENCE, currentFlipToSilence)
        }
    }

    private fun launchAdhanScreen() {
        runCatching { startActivity(buildAdhanActivityIntent()) }
    }

    private fun wakeScreenBriefly() {
        runCatching {
            val pm = getSystemService(PowerManager::class.java) ?: return
            @Suppress("DEPRECATION")
            val wakeLock = pm.newWakeLock(
                PowerManager.SCREEN_BRIGHT_WAKE_LOCK or
                    PowerManager.ACQUIRE_CAUSES_WAKEUP or
                    PowerManager.ON_AFTER_RELEASE,
                "RafiqQuran::AdhanScreenWake"
            )
            wakeLock.setReferenceCounted(false)
            wakeLock.acquire(15_000L)
        }
    }

    private fun releaseAllAudioPlayers() {
        shortTakbirStopRunnable?.let { mainHandler.removeCallbacks(it) }
        shortTakbirStopRunnable = null
        streamWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
        streamWatchdogRunnable = null

        runCatching {
            player?.stop()
            player?.release()
        }
        player = null

        runCatching {
            rawMediaPlayer?.stop()
            rawMediaPlayer?.release()
        }
        rawMediaPlayer = null

        runCatching {
            backupRingtone?.stop()
        }
        backupRingtone = null
        audioBoostController.release()
    }

    private fun scheduleShortTakbirCutoff(shortTakbirs: Boolean) {
        shortTakbirStopRunnable?.let { mainHandler.removeCallbacks(it) }
        shortTakbirStopRunnable = null
        if (shortTakbirs) {
            val runnable = Runnable {
                pauseAudioOnly(markSilenced = false)
            }
            shortTakbirStopRunnable = runnable
            mainHandler.postDelayed(runnable, 7_500L)
        }
    }

    private fun startAudio(audioUrl: String?, shortTakbirs: Boolean) {
        releaseAllAudioPlayers()
        AudioBoostController.ensureAudibleStreamFloor(
            context = this,
            streamType = AudioManager.STREAM_ALARM,
            minFraction = 1.0f
        )

        // للتكبيرتين فقط: نستخدم ملف الأذان المدمج فوراً بلا تأخير شبكة ونقطعه بعد التكبيرتين
        if (shortTakbirs) {
            playBundledOfflineAdhan(shortTakbirs = true)
            return
        }

        // التحقق أولاً من وجود ملف المؤذن محفوظ محلياً لتشغيله أوفلاين بدون انتظار الإنترنت
        val cachedFile = audioUrl?.let { cachedFileForUrl(this, it) }
        if (cachedFile != null && cachedFile.exists() && cachedFile.length() > 8_192L) {
            playWithExoPlayer(Uri.fromFile(cachedFile), isRemoteStream = false, shortTakbirs = false)
            return
        }

        // إذا كان الجهاز غير متصل بالإنترنت، نشغّل أذان مكة المدمج في 0 مللي ثانية بلا أي انتظار صامت
        if (!audioUrl.isNullOrBlank() && isInternetConnected()) {
            playWithExoPlayer(Uri.parse(audioUrl), isRemoteStream = true, shortTakbirs = false)
        } else {
            playBundledOfflineAdhan(shortTakbirs = false)
        }
    }

    private fun isInternetConnected(): Boolean {
        return runCatching {
            val cm = getSystemService(ConnectivityManager::class.java) ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val validated = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            } else {
                true
            }
            hasInternet && validated
        }.getOrDefault(false)
    }

    @OptIn(UnstableApi::class)
    private fun playWithExoPlayer(mediaUri: Uri, isRemoteStream: Boolean, shortTakbirs: Boolean) {
        val exo = runCatching {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(C.USAGE_ALARM)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build()

            ExoPlayer.Builder(this)
                .setAudioAttributes(audioAttributes, true)
                .build()
        }.getOrElse {
            playBundledOfflineAdhan(shortTakbirs)
            return
        }

        exo.volume = 1.0f
        if (exo.audioSessionId > 0) {
            audioBoostController.attachToSession(exo.audioSessionId)
        }

        var reachedReady = false
        var switchedToFallback = false

        if (isRemoteStream) {
            val watchdog = Runnable {
                if (!reachedReady && !switchedToFallback && isAdhanSessionActive && !userManuallySilenced) {
                    switchedToFallback = true
                    playBundledOfflineAdhan(shortTakbirs)
                }
            }
            streamWatchdogRunnable = watchdog
            mainHandler.postDelayed(watchdog, 3_500L)
        }

        exo.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                audioBoostController.attachToSession(audioSessionId)
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    exo.volume = 1.0f
                    if (exo.audioSessionId > 0) {
                        audioBoostController.attachToSession(exo.audioSessionId)
                    }
                    AudioBoostController.ensureAudibleStreamFloor(
                        context = this@AdhanPlaybackService,
                        streamType = AudioManager.STREAM_ALARM,
                        minFraction = 1.0f
                    )
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    reachedReady = true
                    streamWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
                    streamWatchdogRunnable = null
                    exo.volume = 1.0f
                    if (exo.audioSessionId > 0) {
                        audioBoostController.attachToSession(exo.audioSessionId)
                    }
                    AdhanRuntimeState.updatePlayback(isPlaying = true, isSilenced = false)
                } else if (playbackState == Player.STATE_ENDED) {
                    stopFlashAndVibrationAlerts()
                    AdhanRuntimeState.updatePlayback(isPlaying = false)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                if (!switchedToFallback && isAdhanSessionActive && !userManuallySilenced) {
                    switchedToFallback = true
                    streamWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
                    streamWatchdogRunnable = null
                    playBundledOfflineAdhan(shortTakbirs)
                }
            }
        })

        player = exo
        runCatching {
            exo.setMediaItem(MediaItem.fromUri(mediaUri))
            exo.prepare()
            exo.play()
            AdhanRuntimeState.updatePlayback(isPlaying = true, isSilenced = false)
            scheduleShortTakbirCutoff(shortTakbirs)
        }.onFailure {
            playBundledOfflineAdhan(shortTakbirs)
        }
    }

    private fun playBundledOfflineAdhan(shortTakbirs: Boolean) {
        releaseAllAudioPlayers()
        AudioBoostController.ensureAudibleStreamFloor(
            context = this,
            streamType = AudioManager.STREAM_ALARM,
            minFraction = 1.0f
        )

        val rawPlayed = runCatching {
            val mp = MediaPlayer()
            val rawAttrs = android.media.AudioAttributes.Builder()
                .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            mp.setAudioAttributes(rawAttrs)
            val afd = resources.openRawResourceFd(R.raw.adhan_makkah)
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            mp.setVolume(1.0f, 1.0f)
            mp.setOnCompletionListener {
                stopFlashAndVibrationAlerts()
                AdhanRuntimeState.updatePlayback(isPlaying = false)
            }
            mp.setOnErrorListener { _, _, _ ->
                playSystemAlarmRingtoneBackup()
                true
            }
            mp.prepare()
            audioBoostController.attachToSession(mp.audioSessionId)
            mp.start()
            rawMediaPlayer = mp
            true
        }.getOrDefault(false)

        if (rawPlayed) {
            AdhanRuntimeState.updatePlayback(isPlaying = true, isSilenced = false)
            scheduleShortTakbirCutoff(shortTakbirs)
        } else {
            playSystemAlarmRingtoneBackup()
            scheduleShortTakbirCutoff(shortTakbirs)
        }
    }

    private fun playSystemAlarmRingtoneBackup() {
        runCatching {
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            val ringtone = RingtoneManager.getRingtone(applicationContext, alarmUri)
            if (ringtone != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ringtone.isLooping = false
                    ringtone.volume = 1.0f
                }
                @Suppress("DEPRECATION")
                ringtone.streamType = AudioManager.STREAM_ALARM
                ringtone.play()
                backupRingtone = ringtone
                AdhanRuntimeState.updatePlayback(isPlaying = true, isSilenced = false)
            } else {
                stopFlashAndVibrationAlerts()
                AdhanRuntimeState.updatePlayback(isPlaying = false)
            }
        }.onFailure {
            stopFlashAndVibrationAlerts()
            AdhanRuntimeState.updatePlayback(isPlaying = false)
        }
    }

    private fun pauseAudioOnly(markSilenced: Boolean) {
        shortTakbirStopRunnable?.let { mainHandler.removeCallbacks(it) }
        shortTakbirStopRunnable = null
        streamWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
        streamWatchdogRunnable = null
        stopFlashAndVibrationAlerts()
        runCatching { player?.pause() }
        runCatching {
            if (rawMediaPlayer?.isPlaying == true) {
                rawMediaPlayer?.pause()
            }
        }
        runCatching { backupRingtone?.stop() }
        AdhanRuntimeState.updatePlayback(isPlaying = false, isSilenced = markSilenced)
    }

    private fun silenceAudioKeepAlertOpen() {
        userManuallySilenced = true
        pauseAudioOnly(markSilenced = true)
    }

    private fun stopAdhanAndSelf() {
        isAdhanSessionActive = false
        faceDownDetector?.stop()
        faceDownDetector = null
        stopFlashAndVibrationAlerts()
        releaseAllAudioPlayers()
        releasePlaybackWakeLock()
        AdhanRuntimeState.clear()
        runCatching { NotificationManagerCompat.from(this).cancel(NOTIFICATION_ID) }
        sendBroadcast(
            Intent(AdhanAlertActivity.ACTION_CLOSE_ADHAN_SCREEN).setPackage(packageName)
        )
        val saved = NextPrayerNotificationService.cachedSettings
        NextPrayerNotificationService.refresh(
            context = this,
            enabled = saved?.showNextPrayerNotification ?: true,
            settings = saved,
            fromBackground = true
        )
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    private fun registerScreenUnlockReceiver() {
        if (unlockReceiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenUnlockReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(screenUnlockReceiver, filter)
        }
        unlockReceiverRegistered = true
    }

    override fun onDestroy() {
        if (unlockReceiverRegistered) {
            runCatching { unregisterReceiver(screenUnlockReceiver) }
            unlockReceiverRegistered = false
        }
        faceDownDetector?.stop()
        stopFlashAndVibrationAlerts()
        releaseAllAudioPlayers()
        releasePlaybackWakeLock()
        super.onDestroy()
    }

    private fun ensureNotificationChannel() {
        PrayerAlarmReceiver.ensureHeadsUpChannel(this)
    }

    companion object {
        const val ACTION_START_ADHAN = "com.rafiq.quran.action.START_ADHAN"
        const val ACTION_STOP_ADHAN = "com.rafiq.quran.action.STOP_ADHAN"
        const val ACTION_REPLAY_ADHAN = "com.rafiq.quran.action.REPLAY_ADHAN"
        const val ACTION_SILENCE_AUDIO_ONLY = "com.rafiq.quran.action.SILENCE_AUDIO_ONLY"
        const val EXTRA_FORCE_FULLSCREEN_ACTIVITY = "extra_force_fullscreen_activity"
        const val ADHAN_CHANNEL_ID = PrayerAlarmReceiver.PRAYER_HEADS_UP_CHANNEL_ID
        const val NOTIFICATION_ID = PrayerAlarmReceiver.PRAYER_HEADS_UP_NOTIFICATION_ID

        fun cachedFileForUrl(context: Context, audioUrl: String): File {
            val cacheDir = File(context.filesDir, "adhan_cache").apply { if (!exists()) mkdirs() }
            val safeName = audioUrl.substringAfterLast('/').ifBlank { "${audioUrl.hashCode()}.mp3" }
            return File(cacheDir, safeName)
        }

        fun stop(context: Context) {
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_STOP_ADHAN
            }
            runCatching { context.startService(intent) }
        }

        fun replay(context: Context) {
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_REPLAY_ADHAN
            }
            runCatching { context.startService(intent) }
        }

        fun silenceAudioOnly(context: Context) {
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_SILENCE_AUDIO_ONLY
            }
            runCatching { context.startService(intent) }
        }
    }
}
