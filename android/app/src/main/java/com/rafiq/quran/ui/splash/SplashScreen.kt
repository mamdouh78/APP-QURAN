package com.rafiq.quran.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.quran.R
import com.rafiq.quran.ui.theme.BrandCalligraphyFontFamily
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    var navigated by remember { mutableStateOf(false) }

    val scaleAnim = remember { Animatable(0.88f) }
    val alphaAnim = remember { Animatable(0f) }

    fun finishOnce() {
        if (!navigated) {
            navigated = true
            onSplashFinished()
        }
    }

    LaunchedEffect(Unit) {
        alphaAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(Unit) {
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing)
        )
        delay(1850L)
        finishOnce()
    }

    val gold = Color(0xFFD8B25C)
    val emeraldGlass = Color(0xFF052620)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(emeraldGlass)
            .clickable { finishOnce() },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.welcome_arch_bg),
            contentDescription = "خلفية رسالة الترحيب",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // تظليل ناعم جداً بالمنتصف لتحسين التباين دون تغطية القمر أو المسجد
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.32f to Color(0xFF031A16).copy(alpha = 0.16f),
                        0.68f to Color(0xFF031A16).copy(alpha = 0.18f),
                        1.0f to Color.Transparent
                    )
                )
        )

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = emeraldGlass.copy(alpha = 0.84f),
            shadowElevation = 14.dp,
            modifier = Modifier
                .offset(y = (-8).dp)
                .padding(horizontal = 32.dp)
                .widthIn(max = 320.dp)
                .scale(scaleAnim.value)
                .alpha(alphaAnim.value)
                .border(1.5.dp, gold.copy(alpha = 0.72f), RoundedCornerShape(28.dp))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF04201B))
                        .border(1.5.dp, gold.copy(alpha = 0.80f), RoundedCornerShape(22.dp))
                        .padding(4.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "شعار تطبيق رفيق القرآن",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(18.dp))
                    )
                }

                Text(
                    text = "رفيق القرآن",
                    fontFamily = BrandCalligraphyFontFamily,
                    fontSize = 34.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFAF6EC),
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = gold.copy(alpha = 0.18f),
                    modifier = Modifier.border(
                        1.dp,
                        gold.copy(alpha = 0.55f),
                        RoundedCornerShape(999.dp)
                    )
                ) {
                    Text(
                        text = "السلام عليكم ورحمة الله وبركاته",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDE68A),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Text(
                    text = "أهلاً بك في رحاب القرآن الكريم\nنورٌ للقلب وهدايةٌ في كل وقت",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE6F6F1),
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                LinearProgressIndicator(
                    color = gold,
                    trackColor = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier
                        .width(132.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                )
                Text(
                    text = "اضغط للدخول فوراً",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFA7F3D0),
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

