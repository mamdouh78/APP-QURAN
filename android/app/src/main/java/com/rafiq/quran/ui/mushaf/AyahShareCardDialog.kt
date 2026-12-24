package com.rafiq.quran.ui.mushaf

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.rafiq.quran.ui.theme.BrandCalligraphyFontFamily
import com.rafiq.quran.ui.theme.LocalMushafTypography
import java.io.File
import java.io.FileOutputStream

private const val APP_HASHTAG = "#رفيق_القرآن"

enum class AyahCardTheme(
    val label: String,
    val bgStart: Color,
    val bgEnd: Color,
    val borderOuter: Color,
    val borderInner: Color,
    val accent: Color,
    val textMain: Color,
    val textSub: Color,
    val hashtagBg: Color,
    val hashtagText: Color
) {
    EMERALD(
        label = "زمردي ملكي",
        bgStart = Color(0xFF063B32),
        bgEnd = Color(0xFF031E1A),
        borderOuter = Color(0xFFD8B25C),
        borderInner = Color(0x73D8B25C),
        accent = Color(0xFFF2CF7E),
        textMain = Color(0xFFFAF6EC),
        textSub = Color(0xFFCDE8E1),
        hashtagBg = Color(0x2ED8B25C),
        hashtagText = Color(0xFFFDE68A)
    ),
    GOLD(
        label = "رقّ ذهبي",
        bgStart = Color(0xFFFAF2DF),
        bgEnd = Color(0xFFEFE0BE),
        borderOuter = Color(0xFFA77B25),
        borderInner = Color(0x6BA77B25),
        accent = Color(0xFF0A4E42),
        textMain = Color(0xFF1E241F),
        textSub = Color(0xFF5A4A2D),
        hashtagBg = Color(0x1A0A4E42),
        hashtagText = Color(0xFF0A4E42)
    ),
    NIGHT(
        label = "ليلي هادئ",
        bgStart = Color(0xFF0E1726),
        bgEnd = Color(0xFF070C15),
        borderOuter = Color(0xFFC9A243),
        borderInner = Color(0x66C9A243),
        accent = Color(0xFFE7C873),
        textMain = Color(0xFFF8FAFC),
        textSub = Color(0xFFCBD5E1),
        hashtagBg = Color(0x29C9A243),
        hashtagText = Color(0xFFFDE68A)
    )
}

@Composable
fun AyahShareCardDialog(
    ayahText: String,
    surahLabel: String,
    reflection: String? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val mushafTypography = LocalMushafTypography.current
    var selectedTheme by remember { mutableStateOf(AyahCardTheme.EMERALD) }
    var includeReflection by remember { mutableStateOf(!reflection.isNullOrBlank()) }
    val cleanedAyah = remember(ayahText) {
        ayahText.replace("﴿", "").replace("﴾", "").trim()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0B221D),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .border(1.5.dp, Color(0x80D8B25C), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "بطاقة مشاركة الآية الكريمة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFDE68A)
                        )
                        Text(
                            text = "تتضمن هاشتاج $APP_HASHTAG أسفل البطاقة تلقائياً",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFC8DED9)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "إغلاق",
                            tint = Color.White
                        )
                    }
                }

                // معاينة حية للبطاقة المزخرفة
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(selectedTheme.bgStart, selectedTheme.bgEnd)
                            )
                        )
                        .border(2.dp, selectedTheme.borderOuter, RoundedCornerShape(18.dp))
                        .padding(10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, selectedTheme.borderInner, RoundedCornerShape(12.dp))
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "رفيق القرآن",
                            fontFamily = BrandCalligraphyFontFamily,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = selectedTheme.accent
                        )

                        Text(
                            text = "﴿ $cleanedAyah ﴾",
                            fontFamily = mushafTypography.fontFamily,
                            fontSize = if (cleanedAyah.length > 130) 17.sp else 20.sp,
                            lineHeight = 32.sp,
                            color = selectedTheme.textMain,
                            textAlign = TextAlign.Center
                        )

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = selectedTheme.hashtagBg,
                            modifier = Modifier.border(
                                1.dp,
                                selectedTheme.borderInner,
                                RoundedCornerShape(999.dp)
                            )
                        ) {
                            Text(
                                text = surahLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = selectedTheme.accent,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }

                        if (includeReflection && !reflection.isNullOrBlank()) {
                            Text(
                                text = reflection,
                                style = MaterialTheme.typography.bodySmall,
                                color = selectedTheme.textSub,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = selectedTheme.hashtagBg,
                            modifier = Modifier.border(
                                1.dp,
                                selectedTheme.borderOuter,
                                RoundedCornerShape(999.dp)
                            )
                        ) {
                            Text(
                                text = APP_HASHTAG,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = selectedTheme.hashtagText,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                            )
                        }
                        Text(
                            text = "تطبيق رفيق القرآن الكريم",
                            style = MaterialTheme.typography.labelSmall,
                            color = selectedTheme.textSub
                        )
                    }
                }

                // اختيار تصميم البطاقة
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AyahCardTheme.entries.forEach { cardTheme ->
                        val active = cardTheme == selectedTheme
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) Color(0xFFD8B25C) else Color.White.copy(alpha = 0.08f),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedTheme = cardTheme }
                        ) {
                            Text(
                                text = cardTheme.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color(0xFF04241E) else Color(0xFFFAF6EC),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                    }
                }

                if (!reflection.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.07f))
                            .clickable { includeReflection = !includeReflection }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "تضمين خاطرة التدبر أسفل الآية",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFAF6EC)
                        )
                        Checkbox(
                            checked = includeReflection,
                            onCheckedChange = { includeReflection = it }
                        )
                    }
                }

                Button(
                    onClick = {
                        shareAyahCardImage(
                            context = context,
                            ayahText = cleanedAyah,
                            surahLabel = surahLabel,
                            reflection = if (includeReflection) reflection else null,
                            theme = selectedTheme
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD8B25C),
                        contentColor = Color(0xFF04241E)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "مشاركة البطاقة كصورة ($APP_HASHTAG)",
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

private fun shareAyahCardImage(
    context: Context,
    ayahText: String,
    surahLabel: String,
    reflection: String?,
    theme: AyahCardTheme
) {
    try {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // خلفية متدرجة
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                width * 0.25f,
                height.toFloat(),
                theme.bgStart.toArgb(),
                theme.bgEnd.toArgb(),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // إضاءة مركزية ناعمة
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                width / 2f,
                height * 0.45f,
                560f,
                Color(0x26D8B25C).toArgb(),
                Color.Transparent.toArgb(),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glowPaint)

        // إطار إسلامي مزدوج
        val outerFrame = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = theme.borderOuter.toArgb()
        }
        canvas.drawRoundRect(RectF(48f, 48f, width - 48f, height - 48f), 44f, 44f, outerFrame)

        val innerFrame = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = theme.borderInner.toArgb()
        }
        canvas.drawRoundRect(RectF(72f, 72f, width - 72f, height - 72f), 34f, 34f, innerFrame)

        // اسم التطبيق في الأعلى
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accent.toArgb()
            textSize = 58f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("رفيق القرآن", width / 2f, 180f, brandPaint)

        canvas.drawLine(width / 2f - 140f, 218f, width / 2f + 140f, 218f, innerFrame)

        // نص الآية مع التفاف تلقائي RTL
        val ayahFontSize = when {
            ayahText.length > 180 -> 44f
            ayahText.length > 120 -> 50f
            ayahText.length > 75 -> 56f
            else -> 62f
        }
        val ayahTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textMain.toArgb()
            textSize = ayahFontSize
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val ayahLayout = StaticLayout.Builder
            .obtain("﴿ $ayahText ﴾", 0, ayahText.length + 4, ayahTextPaint, width - 200)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(14f, 1.32f)
            .build()

        var cursorY = ((height - 260f - ayahLayout.height) / 2f).coerceAtLeast(290f)
        canvas.save()
        canvas.translate(100f, cursorY)
        ayahLayout.draw(canvas)
        canvas.restore()

        cursorY += ayahLayout.height + 54f

        // اسم السورة ورقم الآية
        val pillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.hashtagBg.toArgb()
            style = Paint.Style.FILL
        }
        val refPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accent.toArgb()
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val refWidth = (refPaint.measureText(surahLabel) + 74f).coerceAtLeast(260f)
        val refRect = RectF(width / 2f - refWidth / 2f, cursorY - 34f, width / 2f + refWidth / 2f, cursorY + 26f)
        canvas.drawRoundRect(refRect, 30f, 30f, pillBgPaint)
        canvas.drawRoundRect(refRect, 30f, 30f, innerFrame)
        canvas.drawText(surahLabel, width / 2f, cursorY + 8f, refPaint)

        // خاطرة التدبر الاختيارية
        if (!reflection.isNullOrBlank()) {
            val reflPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.textSub.toArgb()
                textSize = 30f
            }
            val reflLayout = StaticLayout.Builder
                .obtain(reflection, 0, reflection.length, reflPaint, width - 220)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setMaxLines(3)
                .setLineSpacing(8f, 1.2f)
                .build()
            canvas.save()
            canvas.translate(110f, cursorY + 66f)
            reflLayout.draw(canvas)
            canvas.restore()
        }

        // الهاشتاج أسفل البطاقة
        val footerY = height - 150f
        canvas.drawLine(180f, footerY - 56f, width - 180f, footerY - 56f, innerFrame)

        val hashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.hashtagText.toArgb()
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val hashWidth = (hashPaint.measureText(APP_HASHTAG) + 84f).coerceAtLeast(300f)
        val hashRect = RectF(
            width / 2f - hashWidth / 2f,
            footerY - 34f,
            width / 2f + hashWidth / 2f,
            footerY + 28f
        )
        canvas.drawRoundRect(hashRect, 31f, 31f, pillBgPaint)
        canvas.drawRoundRect(hashRect, 31f, 31f, outerFrame.apply { strokeWidth = 2.5f })
        canvas.drawText(APP_HASHTAG, width / 2f, footerY + 9f, hashPaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textSub.toArgb()
            textSize = 23f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("تطبيق رفيق القرآن الكريم", width / 2f, height - 92f, subPaint)

        val dir = File(context.filesDir, "shared_cards")
        if (!dir.exists()) dir.mkdirs()
        val outFile = File(dir, "rafiq_ayah_card.png")
        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )

        val shareCaption = buildString {
            append("﴿$ayahText﴾\n— $surahLabel")
            if (!reflection.isNullOrBlank()) append("\n\n$reflection")
            append("\n\n$APP_HASHTAG")
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, shareCaption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(sendIntent, "مشاركة الآية الكريمة"))
    } catch (e: Exception) {
        Toast.makeText(context, "تعذر إنشاء صورة المشاركة حالياً", Toast.LENGTH_SHORT).show()
    }
}
