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
        val jd = julianDate(date.year, date.monthValue, date.dayOfMonth) - longitude / (15.0 * 24.0)
        val (declination, eqTime) = sunPosition(jd)
        val tzHours = zoneId.rules.getOffset(now).totalSeconds / 3600.0

        val dhuhrHours = 12.0 + tzHours - (longitude / 15.0) - (eqTime / 60.0)
        val sunriseHours = dhuhrHours - sunHourAngle(0.833, latitude, declination)
        val sunsetHours = dhuhrHours + sunHourAngle(0.833, latitude, declination)
        val fajrHours = dhuhrHours - sunHourAngle(method.fajrAngle, latitude, declination)
        val asrHours = dhuhrHours + asrHourAngle(1.0, latitude, declination)

        val ishaHours = if (method.ishaFixedMinutesAfterMaghrib != null) {
            sunsetHours + (method.ishaFixedMinutesAfterMaghrib / 60.0)
        } else {
            dhuhrHours + sunHourAngle(method.ishaAngle ?: 17.0, latitude, declination)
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
        now: LocalDateTime = LocalDateTime.now()
    ): PrayerTimeItem {
        val today = calculateDailyTimes(
            date = now.toLocalDate(),
            latitude = latitude,
            longitude = longitude,
            method = method,
            offsetsMinutes = offsetsMinutes,
            now = now
        )
        val nextToday = today.firstOrNull { it.dateTime.isAfter(now) && it.type.isAdhanEligible }
        if (nextToday != null) return nextToday.copy(isNext = true)

        val tomorrow = calculateDailyTimes(
            date = now.toLocalDate().plusDays(1),
            latitude = latitude,
            longitude = longitude,
            method = method,
            offsetsMinutes = offsetsMinutes,
            now = now
        )
        return tomorrow.first { it.type == PrayerType.FAJR }.copy(isNext = true)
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
        val eqTime = (q / 15.0) - fixHour(ra)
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
        val normalized = fixHour(hoursValue)
        val totalMinutes = (normalized * 60.0).roundToInt().coerceIn(0, 23 * 60 + 59)
        val hour = totalMinutes / 60
        val minute = totalMinutes % 60
        return date.atTime(hour, minute)
    }

    private fun sinDeg(deg: Double) = sin(Math.toRadians(deg))
    private fun cosDeg(deg: Double) = cos(Math.toRadians(deg))
    private fun fixAngle(a: Double) = a - 360.0 * floor(a / 360.0)
    private fun fixHour(a: Double) = a - 24.0 * floor(a / 24.0)
}
