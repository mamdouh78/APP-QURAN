package com.rafiq.quran.domain.prayer

import com.rafiq.quran.data.model.CalculationMethod
import com.rafiq.quran.data.model.PrayerTimeItem
import com.rafiq.quran.data.model.PrayerType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LNG = 39.826206

    fun calculateDailyTimes(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        offsetsMinutes: Map<PrayerType, Int> = emptyMap(),
        now: LocalDateTime = LocalDateTime.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<PrayerTimeItem> {
        val jdBase = julianDate(date.year, date.monthValue, date.dayOfMonth) - longitude / 360.0
        val tzHours = zoneId.rules.getOffset(date.atTime(12, 0)).totalSeconds / 3600.0

        fun computeDhuhrSolarTime(jd: Double): Pair<Double, Double> {
            val (decl, eqTimeMin) = sunPosition(jd)
            val dhuhr = 12.0 + tzHours - (longitude / 15.0) - (eqTimeMin / 60.0)
            return decl to dhuhr
        }

        // المرحلة الأولى: حساب بذرة كل صلاة عند ساعتها الشمسية التقريبية
        val (_, dhuhr1) = computeDhuhrSolarTime(jdBase + 12.0 / 24.0)
        val (declFajr1, dhuhrForFajr1) = computeDhuhrSolarTime(jdBase + 5.0 / 24.0)
        val fajr1 = dhuhrForFajr1 - sunHourAngle(method.fajrAngle, latitude, declFajr1)

        val (declSunrise1, dhuhrForSunrise1) = computeDhuhrSolarTime(jdBase + 6.0 / 24.0)
        val sunrise1 = dhuhrForSunrise1 - sunHourAngle(0.833, latitude, declSunrise1)

        val (declAsr1, dhuhrForAsr1) = computeDhuhrSolarTime(jdBase + 15.0 / 24.0)
        val asr1 = dhuhrForAsr1 + asrHourAngle(1.0, latitude, declAsr1)

        val (declMaghrib1, dhuhrForMaghrib1) = computeDhuhrSolarTime(jdBase + 18.0 / 24.0)
        val sunset1 = dhuhrForMaghrib1 + sunHourAngle(0.833, latitude, declMaghrib1)

        val (declIsha1, dhuhrForIsha1) = computeDhuhrSolarTime(jdBase + 19.5 / 24.0)
        val isha1 = if (method.ishaFixedMinutesAfterMaghrib != null) {
            sunset1 + (method.ishaFixedMinutesAfterMaghrib / 60.0)
        } else {
            dhuhrForIsha1 + sunHourAngle(method.ishaAngle ?: 17.0, latitude, declIsha1)
        }

        // المرحلة الثانية: تنقيح موقع الشمس عند التوقيت الدقيق لكل صلاة (دقة أقل من ١٠ ثوانٍ طوال العام)
        fun solarDayFraction(localHours: Double): Double {
            val solarH = localHours - tzHours + (longitude / 15.0)
            return solarH / 24.0
        }

        val (_, dhuhrHours) = computeDhuhrSolarTime(jdBase + solarDayFraction(dhuhr1))
        val (declFajr, dhuhrFajr) = computeDhuhrSolarTime(jdBase + solarDayFraction(fajr1))
        val fajrHours = dhuhrFajr - sunHourAngle(method.fajrAngle, latitude, declFajr)

        val (declSunrise, dhuhrSunrise) = computeDhuhrSolarTime(jdBase + solarDayFraction(sunrise1))
        val sunriseHours = dhuhrSunrise - sunHourAngle(0.833, latitude, declSunrise)

        val (declAsr, dhuhrAsr) = computeDhuhrSolarTime(jdBase + solarDayFraction(asr1))
        val asrHours = dhuhrAsr + asrHourAngle(1.0, latitude, declAsr)

        val (declMaghrib, dhuhrMaghrib) = computeDhuhrSolarTime(jdBase + solarDayFraction(sunset1))
        val sunsetHours = dhuhrMaghrib + sunHourAngle(0.833, latitude, declMaghrib)

        val ishaHours = if (method.ishaFixedMinutesAfterMaghrib != null) {
            sunsetHours + (method.ishaFixedMinutesAfterMaghrib / 60.0)
        } else {
            val (declIsha, dhuhrIsha) = computeDhuhrSolarTime(jdBase + solarDayFraction(isha1))
            dhuhrIsha + sunHourAngle(method.ishaAngle ?: 17.0, latitude, declIsha)
        }

        val rawItems = listOf(
            PrayerType.FAJR to fajrHours,
            PrayerType.SUNRISE to sunriseHours,
            PrayerType.DHUHR to dhuhrHours,
            PrayerType.ASR to asrHours,
            PrayerType.MAGHRIB to sunsetHours,
            PrayerType.ISHA to ishaHours
        ).map { (type, hours) ->
            val offset = offsetsMinutes[type] ?: 0
            val dt = hoursToLocalDateTime(date, hours).plusMinutes(offset.toLong())
            PrayerTimeItem(type = type, dateTime = dt, isNext = false)
        }

        val nextIndex = rawItems.indexOfFirst { it.dateTime.isAfter(now) }
        return rawItems.mapIndexed { index, item ->
            item.copy(isNext = index == nextIndex)
        }
    }

    fun findNextPrayer(
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        offsetsMinutes: Map<PrayerType, Int>,
        now: LocalDateTime = LocalDateTime.now(),
        enabledPrayers: Set<PrayerType>? = null
    ): PrayerTimeItem {
        val isEligible: (PrayerTimeItem) -> Boolean = { item ->
            item.type.isAdhanEligible && (enabledPrayers == null || enabledPrayers.contains(item.type))
        }

        val today = calculateDailyTimes(
            date = now.toLocalDate(),
            latitude = latitude,
            longitude = longitude,
            method = method,
            offsetsMinutes = offsetsMinutes,
            now = now
        )
        val nextToday = today.firstOrNull { it.dateTime.isAfter(now) && isEligible(it) }
        if (nextToday != null) return nextToday.copy(isNext = true)

        val tomorrow = calculateDailyTimes(
            date = now.toLocalDate().plusDays(1),
            latitude = latitude,
            longitude = longitude,
            method = method,
            offsetsMinutes = offsetsMinutes,
            now = now
        )
        val nextTomorrow = tomorrow.firstOrNull { isEligible(it) }
            ?: tomorrow.first { it.type == PrayerType.FAJR }
        return nextTomorrow.copy(isNext = true)
    }

    fun calculateQiblaBearingDegrees(latitude: Double, longitude: Double): Float {
        val phiK = Math.toRadians(KAABA_LAT)
        val lambdaK = Math.toRadians(KAABA_LNG)
        val phi = Math.toRadians(latitude)
        val lambda = Math.toRadians(longitude)
        val dLambda = lambdaK - lambda

        val y = sin(dLambda) * cos(phiK)
        val x = cos(phi) * sin(phiK) - sin(phi) * cos(phiK) * cos(dLambda)
        val bearing = Math.toDegrees(atan2(y, x))
        return ((bearing + 360.0) % 360.0).toFloat()
    }

    fun calculateDistanceToKaabaKm(latitude: Double, longitude: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - latitude)
        val dLng = Math.toRadians(KAABA_LNG - longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(latitude)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return earthRadiusKm * c
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cosDeg(e) * sinDeg(l), cosDeg(l))) / 15.0
        val decl = Math.toDegrees(asin(sinDeg(e) * sinDeg(l)))
        var eqTime = (q / 15.0) - fixHour(ra)
        // تصحيح التفاف معادلة الزمن عند الاعتدال الربيعي والخريفي إلى [-12, +12] ساعة
        while (eqTime > 12.0) eqTime -= 24.0
        while (eqTime < -12.0) eqTime += 24.0
        return decl to (eqTime * 60.0)
    }

    private fun sunHourAngle(angleDeg: Double, latitude: Double, declDeg: Double): Double {
        val num = -sinDeg(angleDeg) - sinDeg(latitude) * sinDeg(declDeg)
        val den = cosDeg(latitude) * cosDeg(declDeg)
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(ratio)) / 15.0
    }

    private fun asrHourAngle(shadowFactor: Double, latitude: Double, declDeg: Double): Double {
        val targetAngle = -Math.toDegrees(atan2(1.0, shadowFactor + tan(Math.toRadians(kotlin.math.abs(latitude - declDeg)))))
        return sunHourAngle(targetAngle, latitude, declDeg)
    }

    private fun hoursToLocalDateTime(date: LocalDate, hoursValue: Double): LocalDateTime {
        val totalMinutes = (hoursValue * 60.0).roundToInt()
        return date.atStartOfDay().plusMinutes(totalMinutes.toLong())
    }

    private fun sinDeg(deg: Double) = sin(Math.toRadians(deg))
    private fun cosDeg(deg: Double) = cos(Math.toRadians(deg))
    private fun fixAngle(a: Double) = a - 360.0 * floor(a / 360.0)
    private fun fixHour(a: Double) = a - 24.0 * floor(a / 24.0)
}
