package com.rafiq.quran.ui.calendar

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.rafiq.quran.calendar.HijriCalendarManager
import com.rafiq.quran.calendar.IslamicCalendarCatalog
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import javax.inject.Inject

@HiltViewModel
class HijriCalendarViewModel @Inject constructor(
    private val calendarManager: HijriCalendarManager
) : ViewModel() {

    fun triggerTestNotification() {
        calendarManager.checkAndNotifyUpcomingEvents()
    }
}

private data class SeasonPrepItem(
    val id: String,
    val titleAr: String,
    val subtitleAr: String
)

private val RAJAB_SHABAN_PREP_ITEMS = listOf(
    SeasonPrepItem("mon_thu", "صيام الإثنين والخميس ما استطعت", "سنة ثابتة تعوّد النفس على الصيام قبل رمضان"),
    SeasonPrepItem("white_days", "صيام الأيام البيض (١٣، ١٤، ١٥)", "ثلاثة أيام من كل شهر هجري كصيام الدهر"),
    SeasonPrepItem("daily_wird", "تهيئة الورد اليومي وخطة الختمة", "تثبيت مقدار قراءة يومي يسهل الاستمرار عليه في رمضان"),
    SeasonPrepItem("qada_fasts", "قضاء ما فات من صيام رمضان الماضي", "إبراء الذمة قبل دخول شهر رمضان المبارك"),
    SeasonPrepItem("charity", "صدقة أو مساهمة في إطعام الطعام", "توسعة على المحتاجين وتهيئة لإكثار الخير"),
    SeasonPrepItem("adhkar", "المواظبة على أذكار الصباح والمساء", "حفظ للقلب واللسان وتعويد على دوام الذكر"),
    SeasonPrepItem("istighfar", "التوبة والاستغفار وتصفية القلوب", "الابتعاد عن الخصومات وطلب العفو والرضا"),
    SeasonPrepItem("memorize", "مراجعة أو حفظ سورة للقيام والتراويح", "مراجعة جزء أو سور مختارة لتثبيت القراءة في الصلاة")
)

private fun computeDaysUntilRamadan(hijriToday: HijrahDate?): Int? {
    val today = hijriToday ?: return null
    val currentMonth = runCatching { today.get(ChronoField.MONTH_OF_YEAR) }.getOrNull() ?: return null
    if (currentMonth == 9) return 0
    val startLocal = LocalDate.now()
    for (offset in 1..360) {
        val probe = runCatching { HijrahDate.from(startLocal.plusDays(offset.toLong())) }.getOrNull() ?: continue
        val m = probe.get(ChronoField.MONTH_OF_YEAR)
        val d = probe.get(ChronoField.DAY_OF_MONTH)
        if (m == 9 && d == 1) return offset
    }
    return null
}

@Composable
private fun RajabShabanCompanionCard(
    hijriToday: HijrahDate?
) {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences("rafiq_rajab_shaban", Context.MODE_PRIVATE)
    }
    val currentHijriMonth = remember(hijriToday) {
        runCatching { hijriToday?.get(ChronoField.MONTH_OF_YEAR) }.getOrNull()
    }
    var activeTab by remember(currentHijriMonth) {
        mutableIntStateOf(if (currentHijriMonth == 8) 1 else 0)
    }
    var checkedIds by remember {
        mutableStateOf(prefs.getStringSet("checked_ids", emptySet())?.toSet() ?: emptySet())
    }
    val daysUntilRamadan = remember(hijriToday) { computeDaysUntilRamadan(hijriToday) }
    val seasonSubtitle = when (currentHijriMonth) {
        7 -> "نحن في شهر رجب المبارك"
        8 -> "نحن في شهر شعبان المبارك"
        9 -> "رمضان مبارك — تقبل الله طاعتكم"
        else -> "الاستعداد لموسم الطاعات"
    }
    val progressFraction = (checkedIds.size.toFloat() / RAJAB_SHABAN_PREP_ITEMS.size.toFloat()).coerceIn(0f, 1f)
    val progressPct = (progressFraction * 100f).toInt()

    fun toggleItem(id: String) {
        val updated = if (id in checkedIds) checkedIds - id else checkedIds + id
        checkedIds = updated
        prefs.edit().putStringSet("checked_ids", updated).apply()
    }

    fun resetChecklist() {
        checkedIds = emptySet()
        prefs.edit().remove("checked_ids").apply()
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                RoundedCornerShape(16.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.NightsStay,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "نفحات رجب وشعبان والاستعداد لرمضان",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = seasonSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (daysUntilRamadan != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f),
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            if (daysUntilRamadan == 0) {
                                Text(
                                    text = "رمضان الآن",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            } else {
                                Text(
                                    text = "$daysUntilRamadan",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "يوماً لرمضان",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0 to "شهر رجب (الحرام)", 1 to "شهر شعبان (رفع الأعمال)").forEach { (idx, label) ->
                    val selected = activeTab == idx
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .clickable { activeTab = idx }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (activeTab == 0) {
                        Text(
                            text = "فضل شهر رجب عند أهل السنة والجماعة",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "قال تعالى: ﴿إِنَّ عِدَّةَ الشُّهُورِ عِندَ اللَّهِ اثْنَا عَشَرَ شَهْرًا فِي كِتَابِ اللَّهِ يَوْمَ خَلَقَ السَّمَاوَاتِ وَالْأَرْضَ مِنْهَا أَرْبَعَةٌ حُرُمٌ﴾ (التوبة: ٣٦).",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "• أحد الأشهر الحرم التي يعظّم الله شأنها وينهى فيها عن الظلم والمعاصي.\n• يُستحب الإكثار من التوبة والاستغفار، وصيام الإثنين والخميس والأيام البيض (١٣، ١٤، ١٥).\n• فرصة مبكرة لترتيب ورد القرآن الكريم وقضاء ما فات من رمضان الماضي.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "تنبيه علمي موثق: لم يثبت تخصيص رجب بصيام أو صلاة معينة بحديث صحيح؛ ودعاء «اللهم بارك لنا في رجب وشعبان وبلغنا رمضان» معناه حسن للدعاء، لكنه لم يثبت مرفوعاً بسند صحيح.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "فضل شهر شعبان والاستعداد المباشر لرمضان",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "عن أسامة بن زيد رضي الله عنهما قال النبي ﷺ: «ذَلِكَ شَهْرٌ يَغْفُلُ النَّاسُ عَنْهُ بَيْنَ رَجَبٍ وَرَمَضَانَ، وَهُوَ شَهْرٌ تُرْفَعُ فِيهِ الأَعْمَالُ إِلَى رَبِّ الْعَالَمِينَ، فَأُحِبُّ أَنْ يُرْفَعَ عَمَلِي وَأَنَا صَائِمٌ» (رواه النسائي).",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "• يُسن الإكثار من الصيام لمن استطاع مع تجنب صيام يوم الشك.\n• التمهيد القريب لرمضان: تصفية القلوب، إتمام القضاء، وتكثيف الورد القرآني والصدقة.\n• المحافظة على الأيام البيض (١٣، ١٤، ١٥) وسنة الإثنين والخميس.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "توجيه وسطي: يُغتنم شعبان بالطاعات الثابتة والصفح والاستغفار دون تخصيص ليلة النصف بعبادات غير ثابتة.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "خطة الاستعداد العملية لرمضان",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "تم إنجاز ${checkedIds.size} من ${RAJAB_SHABAN_PREP_ITEMS.size} أعمال ($progressPct%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (checkedIds.isNotEmpty()) {
                        TextButton(onClick = { resetChecklist() }) {
                            Text("إعادة", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressFraction)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }

                RAJAB_SHABAN_PREP_ITEMS.forEach { item ->
                    val done = item.id in checkedIds
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (done) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (done) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                },
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { toggleItem(item.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.titleAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Text(
                                    text = item.subtitleAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HijriCalendarScreen(
    viewModel: HijriCalendarViewModel = hiltViewModel()
) {
    val hijriToday = remember { runCatching { HijrahDate.now() }.getOrNull() }
    val gregToday = remember { LocalDate.now() }

    val weekdayFormatted = remember(gregToday) {
        IslamicCalendarCatalog.formatWeekdayAr(gregToday)
    }

    val hijriFormatted = remember(hijriToday) {
        hijriToday?.let {
            IslamicCalendarCatalog.formatHijriDate(it)
        } ?: "التقويم الهجري"
    }

    val gregFormatted = remember(gregToday) {
        IslamicCalendarCatalog.formatGregorianDateAr(gregToday, includeWeekday = false)
    }

    val orderedEvents = remember(gregToday) {
        IslamicCalendarCatalog.upcomingEventsSorted(gregToday)
    }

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
                    text = "التقويم الهجري والمناسبات",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "عرض متوازي للتاريخ الهجري والميلادي واليوم الموافق مع أبرز المناسبات المباركة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // بطاقة التاريخ الحالي
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "اليوم: $weekdayFormatted",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = hijriFormatted,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "الموافق ميلادياً: $gregFormatted",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Button(
                onClick = viewModel::triggerTestNotification,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("فحص وإرسال تنبيه المناسبات الدينية الحالية")
            }
        }

        // رفيق رجب وشعبان والاستعداد لرمضان
        item {
            RajabShabanCompanionCard(hijriToday = hijriToday)
        }

        item {
            Text(
                text = "المناسبات الهجرية القادمة حسب الترتيب الزمني",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(orderedEvents, key = { "${it.event.hijriDay}_${it.event.hijriMonth}" }) { upcoming ->
            val event = upcoming.event
            val hijriBadgeText = upcoming.hijriDate?.let {
                IslamicCalendarCatalog.formatHijriDate(it, includeYear = true)
            } ?: IslamicCalendarCatalog.formatHijriDayMonth(event.hijriDay, event.hijriMonth)
            val gregorianMatchText = upcoming.gregorianDate?.let { gregDate ->
                "${IslamicCalendarCatalog.formatWeekdayAr(gregDate)} · ${
                    IslamicCalendarCatalog.formatGregorianDateAr(gregDate, includeWeekday = false)
                }"
            }
            val countdownText = when {
                upcoming.daysUntil == 0L -> "اليوم"
                upcoming.daysUntil == 1L -> "غداً"
                upcoming.daysUntil < 400L -> "بعد ${upcoming.daysUntil} يوماً"
                else -> null
            }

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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = event.titleAr,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = event.descriptionAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(start = 10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = hijriBadgeText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            if (countdownText != null) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                                ) {
                                    Text(
                                        text = countdownText,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (gregorianMatchText != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "اليوم الموافق: $gregorianMatchText",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
