package com.rafiq.quran.ui.prayer

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafiq.quran.R
import com.rafiq.quran.prayer.AdhanPlaybackService
import com.rafiq.quran.prayer.AdhanRuntimeState
import com.rafiq.quran.prayer.AdhanScheduler

class AdhanAlertActivity : ComponentActivity() {

    private var closeReceiverRegistered = false

    private val closeScreenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ACTION_CLOSE_ADHAN_SCREEN) {
                finishAndRemoveTask()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // منع إغلاق شاشة الأذان باللمس خارج الإطار، وحصر الإغلاق على زر «إغلاق الأذان» فقط
        setFinishOnTouchOutside(false)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(KeyguardManager::class.java)
            keyguardManager?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        registerCloseReceiver()

        val initialPrayerName = intent.getStringExtra(AdhanScheduler.EXTRA_PRAYER_NAME) ?: "الصلاة"
        val initialPrayerTimeText = intent.getStringExtra(AdhanScheduler.EXTRA_PRAYER_TIME_TEXT) ?: ""
        val initialMuezzinName = intent.getStringExtra(AdhanScheduler.EXTRA_MUEZZIN_NAME) ?: ""
        val initialFlipToSilence = intent.getBooleanExtra(AdhanScheduler.EXTRA_FLIP_TO_SILENCE, true)

        setContent {
            val activeAlert by AdhanRuntimeState.activeAlert.collectAsStateWithLifecycle()
            val prayerName = activeAlert?.prayerName ?: initialPrayerName
            val prayerTimeText = activeAlert?.prayerTimeText ?: initialPrayerTimeText
            val muezzinName = activeAlert?.muezzinName ?: initialMuezzinName
            val flipToSilence = activeAlert?.flipToSilence ?: initialFlipToSilence
            val flashWithAdhan = activeAlert?.flashWithAdhan ?: true
            val vibrateWithAdhan = activeAlert?.vibrateWithAdhan ?: true
            val isAudioPlaying = activeAlert?.isAudioPlaying ?: true

            // منع زر الرجوع من إغلاق شاشة الأذان بدون الضغط على «إغلاق الأذان»
            BackHandler(enabled = true) {}

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF042F2E), Color(0xFF0B1118))
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(top = 36.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = Color(0xFF0F766E).copy(alpha = 0.35f),
                                modifier = Modifier
                                    .size(96.dp)
                                    .border(
                                        1.5.dp,
                                        Color(0xFFD4AF37).copy(alpha = 0.65f),
                                        RoundedCornerShape(24.dp)
                                    )
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.app_logo),
                                    contentDescription = "أيقونة رفيق القرآن",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(24.dp))
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = "حان الآن موعد أذان $prayerName",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )

                            if (prayerTimeText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "$prayerTimeText · $muezzinName",
                                    fontSize = 15.sp,
                                    color = Color(0xFF99F6E4)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.1f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VolumeUp,
                                        contentDescription = null,
                                        tint = Color(0xFF5EEAD4),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isAudioPlaying) {
                                            val alerts = buildList {
                                                if (flashWithAdhan) add("فلاش")
                                                if (vibrateWithAdhan) add("اهتزاز")
                                            }.joinToString(" + ")
                                            if (alerts.isNotEmpty()) {
                                                "الأذان يصدح الآن ($alerts) · لا يُغلق تلقائياً"
                                            } else {
                                                "الأذان يصدح الآن · لا يُغلق تلقائياً"
                                            }
                                        } else {
                                            "انتهى صوت الأذان · اضغط «إغلاق الأذان» للإنهاء"
                                        },
                                        fontSize = 12.sp,
                                        color = Color(0xFFE2E8F0)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "دعاء بعد الأذان",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF5EEAD4)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "«اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ، وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ»",
                                    fontSize = 17.sp,
                                    lineHeight = 30.sp,
                                    color = Color(0xFFF1F5F9),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 24.dp)
                        ) {
                            if (flipToSilence && isAudioPlaying) {
                                Text(
                                    text = "يمكنك قلب الهاتف لأسفل (Face Down) لكتم الصوت مع بقاء الشاشة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF94A3B8),
                                    textAlign = TextAlign.Center
                                )
                            }

                            if (!isAudioPlaying) {
                                OutlinedButton(
                                    onClick = {
                                        AdhanPlaybackService.replay(this@AdhanAlertActivity)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Replay,
                                        contentDescription = null,
                                        tint = Color(0xFF5EEAD4),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text(
                                        text = "إعادة تشغيل الأذان",
                                        color = Color(0xFF5EEAD4),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    // إغلاق الأذان فقط وإزالة مهمته المستقلة دون إغلاق التطبيق الرئيسي
                                    AdhanPlaybackService.stop(this@AdhanAlertActivity)
                                    finishAndRemoveTask()
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF0F766E),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = "إغلاق الأذان",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        if (closeReceiverRegistered) {
            runCatching { unregisterReceiver(closeScreenReceiver) }
            closeReceiverRegistered = false
        }
        super.onDestroy()
    }

    private fun registerCloseReceiver() {
        if (closeReceiverRegistered) return
        val filter = IntentFilter(ACTION_CLOSE_ADHAN_SCREEN)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(closeScreenReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(closeScreenReceiver, filter)
        }
        closeReceiverRegistered = true
    }

    companion object {
        const val ACTION_CLOSE_ADHAN_SCREEN = "com.rafiq.quran.action.CLOSE_ADHAN_SCREEN"
    }
}
