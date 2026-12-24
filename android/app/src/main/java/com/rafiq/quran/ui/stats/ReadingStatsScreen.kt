package com.rafiq.quran.ui.stats

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.rafiq.quran.data.db.ReadingSessionDao
import com.rafiq.quran.data.db.ReadingSessionEntity
import com.rafiq.quran.ui.theme.LocalHomePalette
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlin.math.ceil

data class ReadingStatsUiState(
    val sessions: List<ReadingSessionEntity> = emptyList(),
    val totalPagesRead: Int = 0,
    val totalDurationSeconds: Long = 0L
) {
    val totalHours: Double get() = totalDurationSeconds / 3600.0
    val totalMinutes: Long get() = (totalDurationSeconds % 3600) / 60
}

@HiltViewModel
class ReadingStatsViewModel @Inject constructor(
    private val dao: ReadingSessionDao
) : ViewModel() {

    val uiState: StateFlow<ReadingStatsUiState> = combine(
        dao.getAllSessions(),
        dao.getTotalPagesRead(),
        dao.getTotalDurationSeconds()
    ) { sessions, totalPages, totalSec ->
        ReadingStatsUiState(
            sessions = sessions,
            totalPagesRead = totalPages ?: 0,
            totalDurationSeconds = totalSec ?: 0L
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReadingStatsUiState()
    )

    fun logReadingSession(pages: Int = 10, durationSeconds: Long = 900L) {
        viewModelScope.launch {
            val today = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
            dao.insertSession(
                ReadingSessionEntity(
                    dateString = today,
                    pagesReadCount = pages,
                    durationSeconds = durationSeconds
                )
            )
        }
    }
}

private const val TOTAL_PAGES = 604
private const val PLAN_PREFS = "rafiq_khatmah_plan_v1"

@Composable
fun ReadingStatsScreen(
    viewModel: ReadingStatsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val homePalette = LocalHomePalette.current
    val prefs = remember { context.getSharedPreferences(PLAN_PREFS, Context.MODE_PRIVATE) }

    var targetDays by remember { mutableIntStateOf(prefs.getInt("target_days", 30).coerceIn(5, 365)) }
    var startDateIso by remember {
        mutableStateOf(
            prefs.getString("start_date", LocalDate.now().toString()) ?: LocalDate.now().toString()
        )
    }
    var planCompletedPages by remember { mutableIntStateOf(prefs.getInt("completed_pages", 0).coerceIn(0, TOTAL_PAGES)) }
    var startPage by remember { mutableIntStateOf(prefs.getInt("start_page", 1).coerceIn(1, TOTAL_PAGES)) }

    fun savePlan(days: Int, startIso: String, sPage: Int, completed: Int) {
        targetDays = days
        startDateIso = startIso
        startPage = sPage
        planCompletedPages = completed
        prefs.edit()
            .putInt("target_days", days)
            .putString("start_date", startIso)
            .putInt("start_page", sPage)
            .putInt("completed_pages", completed)
            .apply()
    }

    val effectiveRead = maxOf(planCompletedPages, state.totalPagesRead).coerceAtMost(TOTAL_PAGES)
    val startLocalDate = runCatching { LocalDate.parse(startDateIso) }.getOrDefault(LocalDate.now())
    val elapsedDays = (ChronoUnit.DAYS.between(startLocalDate, LocalDate.now()).toInt() + 1).coerceAtLeast(1)
    val remainingDays = (targetDays - elapsedDays + 1).coerceAtLeast(1)
    val remainingPages = (TOTAL_PAGES - effectiveRead).coerceAtLeast(0)
    val baseDaily = ceil((TOTAL_PAGES - (startPage - 1)).coerceAtLeast(1).toDouble() / targetDays).toInt().coerceAtLeast(1)
    val expectedByToday = ((startPage - 1) + baseDaily * (elapsedDays - 1).coerceAtLeast(0)).coerceAtMost(TOTAL_PAGES)
    val missedPages = (expectedByToday - effectiveRead).coerceAtLeast(0)
    val adjustedDaily = if (remainingPages == 0) 0 else ceil(remainingPages.toDouble() / remainingDays).toInt().coerceAtLeast(1)
    val progressFloat = (effectiveRead.toFloat() / TOTAL_PAGES).coerceIn(0f, 1f)
    val estimatedFinish = LocalDate.now().plusDays((remainingDays - 1).coerceAtLeast(0).toLong()).toString()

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
                    text = "خطة الختمة والإحصائيات",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "خطة مرنة تعيد جدولة الصفحات تلقائياً عند فوات أي يوم",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // بطاقة خطة الختمة المرنة
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, homePalette.goldBorder, RoundedCornerShape(18.dp))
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
                        Text(
                            text = "مدة الختمة المستهدفة",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "الانتهاء المتوقع: $estimatedFinish",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(15, 30, 45, 60).forEach { days ->
                            FilterChip(
                                selected = targetDays == days,
                                onClick = {
                                    savePlan(
                                        days = days,
                                        startIso = LocalDate.now().toString(),
                                        sPage = (effectiveRead + 1).coerceAtMost(TOTAL_PAGES),
                                        completed = effectiveRead
                                    )
                                },
                                label = { Text("$days ي") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniPlanStat("الورد اليومي", "$adjustedDaily ص", Modifier.weight(1f))
                        MiniPlanStat("المتبقي", "$remainingPages ص", Modifier.weight(1f))
                        MiniPlanStat("الأيام", "$remainingDays ي", Modifier.weight(1f))
                    }

                    LinearProgressIndicator(
                        progress = { progressFloat },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "التقدم الكلي: $effectiveRead / $TOTAL_PAGES صفحة (${(progressFloat * 100).toInt()}%)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (missedPages > 0) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFD97706).copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFD97706).copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "متأخر عن الجدول بـ $missedPages صفحة",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309)
                                )
                                Button(
                                    onClick = {
                                        savePlan(
                                            days = remainingDays,
                                            startIso = LocalDate.now().toString(),
                                            sPage = (effectiveRead + 1).coerceAtMost(TOTAL_PAGES),
                                            completed = effectiveRead
                                        )
                                        Toast.makeText(
                                            context,
                                            "تمت إعادة توزيع المتبقي: $adjustedDaily صفحة يومياً",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("إعادة توزيع المتبقي تلقائياً ($adjustedDaily ص/يوم)")
                                }
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                savePlan(
                                    days = remainingDays,
                                    startIso = LocalDate.now().toString(),
                                    sPage = (effectiveRead + 1).coerceAtMost(TOTAL_PAGES),
                                    completed = effectiveRead
                                )
                                Toast.makeText(context, "تم تحديث موازنة الجدول اليومي", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تحديث وإعادة موازنة الجدول اليومي")
                        }
                    }
                }
            }
        }

        // بطاقة إجماليات الإحصائيات
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    title = "الصفحات المقروءة",
                    value = "$effectiveRead صفحة",
                    icon = Icons.Rounded.MenuBook,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    title = "الوقت المستغرق",
                    value = "${state.totalHours.toInt()} س ${state.totalMinutes} د",
                    icon = Icons.Rounded.Timer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.logReadingSession(4, 480L)
                        savePlan(targetDays, startDateIso, startPage, (effectiveRead + 4).coerceAtMost(TOTAL_PAGES))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+٤ ص")
                }
                Button(
                    onClick = {
                        val daily = adjustedDaily.coerceAtLeast(4)
                        viewModel.logReadingSession(daily, 900L)
                        savePlan(targetDays, startDateIso, startPage, (effectiveRead + daily).coerceAtMost(TOTAL_PAGES))
                    },
                    modifier = Modifier.weight(1.4f)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ورد اليوم")
                }
                OutlinedButton(
                    onClick = {
                        viewModel.logReadingSession(20, 1800L)
                        savePlan(targetDays, startDateIso, startPage, (effectiveRead + 20).coerceAtMost(TOTAL_PAGES))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+جزء")
                }
            }
        }

        item {
            Text(
                text = "السجل اليومي للتلاوات",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (state.sessions.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "لا توجد جلسات مسجلة حتى الآن. اضغط على أزرار التسجيل أعلاه لمتابعة ختمتك.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(state.sessions, key = { it.id }) { session ->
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
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "تاريخ الجلسة: ${session.dateString}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "الصفحات: ${session.pagesReadCount} صفحات · المدة: ${session.durationSeconds / 60} دقيقة",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "+${session.pagesReadCount}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniPlanStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun StatMetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.border(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
            RoundedCornerShape(16.dp)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

