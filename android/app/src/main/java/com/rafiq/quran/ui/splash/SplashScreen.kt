package com.rafiq.quran.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.quran.R
import com.rafiq.quran.ui.theme.LocalHomePalette
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    val palette = LocalHomePalette.current
    var navigated by remember { mutableStateOf(false) }

    val scaleAnim = remember { Animatable(0.84f) }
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
        delay(1250L)
        finishOnce()
    }

    val bgTop = palette.emeraldHeaderBg
    val bgBottom = Color(0xFF03221D)
    val gold = Color(0xFFD8B25C)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(bgTop, Color(0xFF073B32), bgBottom)
                )
            )
            .clickable { finishOnce() }
    ) {
        // زخرفة إسلامية هندسية خفيفة في الخلفية
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.41f)
            val radii = listOf(115.dp.toPx(), 155.dp.toPx(), 200.dp.toPx())
            radii.forEachIndexed { idx, r ->
                drawCircle(
                    color = gold.copy(alpha = 0.14f - idx * 0.03f),
                    radius = r,
                    center = center,
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
            val sqSize = 196.dp.toPx()
            for (angle in listOf(0f, 45f)) {
                rotate(degrees = angle, pivot = center) {
                    drawRect(
                        color = gold.copy(alpha = 0.16f),
                        topLeft = Offset(center.x - sqSize / 2f, center.y - sqSize / 2f),
                        size = Size(sqSize, sqSize),
                        style = Stroke(width = 1.1.dp.toPx())
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 28.dp, vertical = 36.dp)
                .alpha(alphaAnim.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.scale(scaleAnim.value)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(144.dp)
                        .clip(RoundedCornerShape(34.dp))
                        .background(Color(0xFF052E28))
                        .border(2.dp, gold.copy(alpha = 0.78f), RoundedCornerShape(34.dp))
                        .padding(6.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "شعار تطبيق رفيق القرآن",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(28.dp))
                    )
                }

                Text(
                    text = "رفيق القرآن",
                    style = MaterialTheme.typography.headlineLarge,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFAF6EC)
                )

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = gold.copy(alpha = 0.16f),
                    modifier = Modifier.border(1.dp, gold.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                ) {
                    Text(
                        text = "السلام عليكم ورحمة الله وبركاته",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDE68A),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                    )
                }

                Text(
                    text = "أهلاً بك في رحاب القرآن الكريم\nنورٌ للقلب وهدايةٌ في كل وقت",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFE2F5F0),
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                LinearProgressIndicator(
                    color = gold,
                    trackColor = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier
                        .width(140.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                )
                Text(
                    text = "جاري فتح المصحف الشريف... (اضغط للدخول فوراً)",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF99F6E4),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
