package com.rafiq.quran.ui.recitation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.quran.audio.SpeechRecognitionState
import com.rafiq.quran.domain.recitation.LiveRecitationProgress
import com.rafiq.quran.domain.recitation.RecitedWordDiff
import com.rafiq.quran.domain.recitation.WordMatchStatus

/**
 * مكون TarteelView التفاعلي للتسميع المباشر كلمة بكلمة:
 * - يربط واجهة Android SpeechRecognizer لالتقاط التلاوة الحية باللغة العربية.
 * - يبني AnnotatedString فوري يلوّن الكلمات المطابقة بالأخضر والأخطاء باللون الأحمر مع توضيح الصواب.
 * - يدعم أيضاً الإدخال الكتابي المباشر للمقارنة اللحظية مع النص القرآني.
 */
@Composable
fun TarteelView(
    targetLabel: String,
    progress: LiveRecitationProgress?,
    inputMode: RecitationInputMode,
    speechState: SpeechRecognitionState,
    transcriptInput: String,
    liveCombinedTranscript: String,
    hasMicPermission: Boolean,
    fontFamily: FontFamily,
    onSelectInputMode: (RecitationInputMode) -> Unit,
    onStartVoiceOrRequestPermission: () -> Unit,
    onStopVoice: () -> Unit,
    onTranscriptInputChange: (String) -> Unit,
    onEvaluate: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedRms by animateFloatAsState(
        targetValue = if (speechState.isListening) (speechState.rmsDb / 12f).coerceIn(0.08f, 1f) else 0f,
        animationSpec = tween(durationMillis = 110),
        label = "tarteel_rms"
    )

    val liveAnnotatedText = remember(progress, speechState.partialTranscript) {
        buildTarteelAnnotatedText(
            progress = progress,
            partialTranscript = speechState.partialTranscript
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // لوحة عرض النص المسمّع في الوقت الفعلي باستخدام AnnotatedString
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.5.dp,
                    color = if (speechState.isListening) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    },
                    shape = RoundedCornerShape(16.dp)
                )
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
                    Column {
                        Text(
                            text = "TarteelView · التسميع المباشر",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = targetLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (progress != null && progress.totalExpectedWords > 0) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${progress.revealedCount} / ${progress.totalExpectedWords} كلمة",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            if (progress.isCompleted) {
                                Text(
                                    text = if (progress.errorCount == 0) "✓ إتقان تام" else "✓ اكتمل التسميع",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF16A34A),
                                    fontWeight = FontWeight.Bold
                                )
                            } else if (progress.errorCount > 0) {
                                Text(
                                    text = "أخطاء: ${progress.errorCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFDC2626),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                if (progress == null || (progress.liveWords.isEmpty() && speechState.partialTranscript.isBlank())) {
                    Text(
                        text = "النص الأصلي مخفي — ابدأ التلاوة عبر الميكروفون أو الكتابة، وسيُعرض هنا عبر AnnotatedString كلمة بكلمة مع تلوين الأخطاء باللون الأحمر وتوضيح الصواب فوراً.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = liveAnnotatedText,
                            fontFamily = fontFamily,
                            fontSize = 20.sp,
                            lineHeight = 38.sp,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // وحدة التحكم في SpeechRecognizer أو الإدخال الكتابي المباشر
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
            Column(modifier = Modifier.padding(14.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RecitationInputMode.entries.forEach { mode ->
                        FilterChip(
                            selected = inputMode == mode,
                            onClick = { onSelectInputMode(mode) },
                            label = { Text(mode.titleAr) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (inputMode == RecitationInputMode.VOICE) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val isListening = speechState.isListening
                        Button(
                            onClick = {
                                if (isListening) onStopVoice() else onStartVoiceOrRequestPermission()
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isListening) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            ),
                            modifier = Modifier.size(72.dp)
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = if (isListening) "إيقاف التسميع" else "بدء التسميع بالصوت",
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (isListening) {
                            LinearProgressIndicator(
                                progress = { animatedRms },
                                modifier = Modifier
                                    .fillMaxWidth(0.7f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Text(
                            text = when {
                                isListening -> "SpeechRecognizer نشط — يتلقى تلاوتك كلمة بكلمة (${speechState.rmsDb.toInt()} dB)"
                                !hasMicPermission -> "اضغط لمنح صلاحية الميكروفون وبدء التسميع"
                                else -> "اضغط على الميكروفون وابدأ التلاوة لتُقارن وتُلوَّن لحظياً"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        speechState.errorMessage?.let { error ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = error,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFDC2626),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = transcriptInput,
                        onValueChange = onTranscriptInputChange,
                        label = { Text("اكتب التلاوة كلمة بكلمة للمقارنة الفورية") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onEvaluate,
                        enabled = liveCombinedTranscript.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("تقييم الجلسة وعرض الملخص")
                    }
                    OutlinedButton(onClick = onReset) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إعادة")
                    }
                }
            }
        }
    }
}

/**
 * بناء AnnotatedString للتسميع اللحظي:
 * الكلمات المطابقة باللون الأخضر، والكلمات غير المطابقة أو الناقصة أو الزائدة باللون الأحمر مع توضيح الصواب.
 */
fun buildTarteelAnnotatedText(
    progress: LiveRecitationProgress?,
    partialTranscript: String = ""
): AnnotatedString = buildAnnotatedString {
    if (progress != null) {
        progress.liveWords.forEachIndexed { index, token ->
            if (index > 0) append("  ")
            when (token.status) {
                WordMatchStatus.MATCHED -> {
                    withStyle(
                        SpanStyle(
                            color = Color(0xFF15803D),
                            fontWeight = FontWeight.SemiBold,
                            background = Color(0xFFDCFCE7).copy(alpha = 0.65f)
                        )
                    ) {
                        append(token.expectedWord.orEmpty())
                    }
                }

                WordMatchStatus.MISMATCHED -> {
                    withStyle(
                        SpanStyle(
                            color = Color(0xFFDC2626),
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.LineThrough,
                            background = Color(0xFFFEE2E2)
                        )
                    ) {
                        append(token.spokenWord.orEmpty())
                    }
                    append(" ")
                    withStyle(
                        SpanStyle(
                            color = Color(0xFF991B1B),
                            fontWeight = FontWeight.Bold,
                            background = Color(0xFFFECACA).copy(alpha = 0.7f)
                        )
                    ) {
                        append("(الصواب: ${token.expectedWord.orEmpty()})")
                    }
                }

                WordMatchStatus.MISSING -> {
                    withStyle(
                        SpanStyle(
                            color = Color(0xFFDC2626),
                            fontWeight = FontWeight.Bold,
                            background = Color(0xFFFEE2E2)
                        )
                    ) {
                        append("[ناقص: ${token.expectedWord.orEmpty()}]")
                    }
                }

                WordMatchStatus.EXTRA -> {
                    withStyle(
                        SpanStyle(
                            color = Color(0xFFB91C1C),
                            fontWeight = FontWeight.Medium,
                            textDecoration = TextDecoration.LineThrough,
                            background = Color(0xFFFEE2E2)
                        )
                    ) {
                        append("[زائد: ${token.spokenWord.orEmpty()}]")
                    }
                }
            }
        }
    }

    val cleanPartial = partialTranscript.trim()
    if (cleanPartial.isNotEmpty() && (progress == null || progress.liveWords.isEmpty())) {
        withStyle(SpanStyle(color = Color(0xFF475569), fontWeight = FontWeight.Normal)) {
            append(cleanPartial)
        }
    }
}

/**
 * بناء AnnotatedString لملخص الفروقات في كل آية مع تلوين الأخطاء باللون الأحمر.
 */
fun buildAyahDiffAnnotatedString(wordDiffs: List<RecitedWordDiff>): AnnotatedString = buildAnnotatedString {
    wordDiffs.forEachIndexed { index, diff ->
        if (index > 0) append("  ")
        when (diff.status) {
            WordMatchStatus.MATCHED -> {
                withStyle(
                    SpanStyle(
                        color = Color(0xFF15803D),
                        fontWeight = FontWeight.SemiBold,
                        background = Color(0xFFDCFCE7).copy(alpha = 0.6f)
                    )
                ) {
                    append(diff.expectedWord.orEmpty())
                }
            }

            WordMatchStatus.MISMATCHED -> {
                withStyle(
                    SpanStyle(
                        color = Color(0xFFDC2626),
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.LineThrough,
                        background = Color(0xFFFEE2E2)
                    )
                ) {
                    append(diff.spokenWord.orEmpty())
                }
                append(" ")
                withStyle(
                    SpanStyle(
                        color = Color(0xFF991B1B),
                        fontWeight = FontWeight.Bold,
                        background = Color(0xFFFECACA).copy(alpha = 0.7f)
                    )
                ) {
                    append("(الصواب: ${diff.expectedWord.orEmpty()})")
                }
            }

            WordMatchStatus.MISSING -> {
                withStyle(
                    SpanStyle(
                        color = Color(0xFFDC2626),
                        fontWeight = FontWeight.Bold,
                        background = Color(0xFFFEE2E2)
                    )
                ) {
                    append("[مفقودة: ${diff.expectedWord.orEmpty()}]")
                }
            }

            WordMatchStatus.EXTRA -> {
                withStyle(
                    SpanStyle(
                        color = Color(0xFFB91C1C),
                        textDecoration = TextDecoration.LineThrough,
                        background = Color(0xFFFEE2E2)
                    )
                ) {
                    append("[زائدة: ${diff.spokenWord.orEmpty()}]")
                }
            }
        }
    }
}
