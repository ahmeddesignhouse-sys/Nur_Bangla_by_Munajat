package com.example.util

import com.example.data.model.AsrMethod
import com.example.data.model.BangladeshiDistricts
import com.example.data.model.CalculationMethod
import com.example.data.model.DailyPrayerSchedule
import com.example.data.model.ForbiddenTimeKind
import com.example.data.model.ForbiddenTimeWindow
import com.example.data.model.MakruhRules
import com.example.data.model.NextWaqtInfo
import com.example.data.model.WaqtType
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

/**
 * Universal Astronomical Prayer Time Calculator calibrated against Islamic Foundation Bangladesh
 * (Dhaka perpetual table) and automatically adapting worldwide via GPS & timezone resolution.
 */
object PrayerTimeCalculator {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206
    private const val SUNRISE_SUNSET_ANGLE = 0.8333

    fun isInsideBangladesh(latitude: Double, longitude: Double): Boolean {
        return latitude in 20.3..26.7 && longitude in 88.0..92.7
    }

    /**
     * Resolves the correct TimeZone for a coordinate pair:
     * - Manual Bangladesh district or coordinates inside Bangladesh -> Asia/Dhaka (GMT+6)
     * - Worldwide GPS -> uses IANA regional timezone (preserving DST & half-hour offsets like India +5:30),
     *   else device TimeZone if its offset matches solar longitude within 2h, else approximate GMT offset.
     */
    fun resolveTimeZone(
        latitude: Double,
        longitude: Double,
        isManualDistrict: Boolean,
        atMillis: Long = System.currentTimeMillis()
    ): TimeZone {
        if (isManualDistrict || isInsideBangladesh(latitude, longitude)) {
            return TimeZone.getTimeZone("Asia/Dhaka")
        }

        val regionalTzId: String? = when {
            latitude in 23.6..37.1 && longitude in 60.8..74.6 -> "Asia/Karachi"
            latitude in 6.0..37.0 && longitude in 68.0..97.5 -> "Asia/Kolkata"
            latitude in 24.4..26.2 && longitude in 50.7..51.7 -> "Asia/Qatar"
            latitude in 28.5..30.2 && longitude in 46.5..48.6 -> "Asia/Kuwait"
            latitude in 16.5..26.4 && longitude in 52.0..59.9 -> "Asia/Dubai"
            latitude in 12.0..33.0 && longitude in 34.0..52.0 -> "Asia/Riyadh"
            latitude in 22.0..31.7 && longitude in 24.7..34.0 -> "Africa/Cairo"
            latitude in 1.1..1.5 && longitude in 103.6..104.1 -> "Asia/Singapore"
            latitude in 1.0..7.5 && longitude in 99.5..119.5 -> "Asia/Kuala_Lumpur"
            latitude in -11.0..6.0 && longitude in 95.0..115.0 -> "Asia/Jakarta"
            latitude in 30.0..46.0 && longitude in 129.0..146.0 -> "Asia/Tokyo"
            latitude in -44.0..-10.0 && longitude in 140.0..154.0 -> "Australia/Sydney"
            latitude in -47.0..-34.0 && longitude in 166.0..179.0 -> "Pacific/Auckland"
            latitude in 36.0..42.5 && longitude in 26.0..45.0 -> "Europe/Istanbul"
            latitude in 49.0..60.0 && longitude in -10.5..2.0 -> "Europe/London"
            latitude in 36.0..60.0 && longitude in 2.0..24.0 -> "Europe/Berlin"
            latitude in 24.0..60.0 && longitude in -141.0..-52.0 -> when {
                longitude > -85.0 -> "America/New_York"
                longitude > -102.0 -> "America/Chicago"
                longitude > -115.0 -> "America/Denver"
                else -> "America/Los_Angeles"
            }
            else -> null
        }
        if (regionalTzId != null) {
            return TimeZone.getTimeZone(regionalTzId)
        }

        val deviceTz = TimeZone.getDefault()
        val deviceOffsetHours = deviceTz.getOffset(atMillis) / 3_600_000.0
        val solarOffsetHours = longitude / 15.0
        if (abs(deviceOffsetHours - solarOffsetHours) <= 2.0) {
            return deviceTz
        }

        val approxHours = (longitude / 15.0).roundToInt().coerceIn(-12, 14)
        val sign = if (approxHours >= 0) "+" else "-"
        return TimeZone.getTimeZone("GMT$sign${abs(approxHours)}")
    }

    fun formatTimeZoneLabel(
        tz: TimeZone,
        atMillis: Long = System.currentTimeMillis(),
        isEnglish: Boolean = false
    ): String = formatTimeZoneLabel(tz, atMillis, lang = if (isEnglish) LANG_EN else LANG_BN)

    fun formatTimeZoneLabel(
        tz: TimeZone,
        atMillis: Long = System.currentTimeMillis(),
        lang: String
    ): String {
        val offsetMins = tz.getOffset(atMillis) / 60_000
        val sign = if (offsetMins >= 0) "+" else "-"
        val absMins = abs(offsetMins)
        val hours = absMins / 60
        val mins = absMins % 60
        val raw = if (mins == 0) {
            "GMT$sign$hours"
        } else {
            String.format(Locale.US, "GMT%s%d:%02d", sign, hours, mins)
        }
        return BanglaUtils.formatDigits(raw, lang)
    }

    fun resolveCalculationMethod(
        latitude: Double,
        longitude: Double,
        preferred: CalculationMethod
    ): CalculationMethod {
        if (preferred != CalculationMethod.AUTO) return preferred
        return when {
            // Bangladesh, India, Pakistan, South Asia
            latitude in 5.0..37.0 && longitude in 60.0..98.0 -> CalculationMethod.BANGLADESH_KARACHI
            // Saudi Arabia / Gulf
            latitude in 12.0..32.0 && longitude in 34.0..60.0 -> CalculationMethod.UMM_AL_QURA
            // North America
            longitude < -50.0 -> CalculationMethod.ISNA
            // Egypt & Africa
            latitude in -35.0..32.0 && longitude in -18.0..35.0 -> CalculationMethod.EGYPT
            // Europe & Rest of World
            else -> CalculationMethod.MWL
        }
    }

    fun calculateForDate(
        calendar: Calendar,
        latitude: Double,
        longitude: Double,
        asrMethod: AsrMethod,
        timeZoneHours: Double,
        calculationMethod: CalculationMethod = CalculationMethod.AUTO,
        timeZoneLabel: String = "GMT+6"
    ): DailyPrayerSchedule {
        val effectiveMethod = resolveCalculationMethod(latitude, longitude, calculationMethod)
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)
        val (decl, eqT) = sunPosition(jd + 0.5)

        val transit = 12.0 + timeZoneHours - longitude / 15.0 - eqT
        val sunriseHours = transit - hourAngle(latitude, decl, SUNRISE_SUNSET_ANGLE)
        val sunsetHours = transit + hourAngle(latitude, decl, SUNRISE_SUNSET_ANGLE)
        val nightDurationHours = (24.0 - (sunsetHours - sunriseHours)).coerceAtLeast(1.0)

        // Use standard Angle-Based high-latitude rule (MWL/ISNA) when sun never reaches Fajr/Isha depression
        // angle in summer (e.g. London/Europe/Canada June-July), leaving normal latitudes 100% unchanged.
        val fajrHours = hourAngleOrNull(latitude, decl, effectiveMethod.fajrAngle)?.let { transit - it }
            ?: (sunriseHours - (effectiveMethod.fajrAngle / 60.0) * nightDurationHours)

        val asrShadow = asrMethod.shadowFactor.toDouble()
        val asrAngle = -Math.toDegrees(atan(1.0 / (asrShadow + tan(Math.toRadians(abs(latitude - decl))))))
        val asrHours = transit + hourAngle(latitude, decl, asrAngle)

        val sunriseMin = toMinutes(sunriseHours)
        val sunsetMin = toMinutes(sunsetHours)
        val solarNoonMin = toMinutes(transit)

        // Single canonical Makruh windows built from the exact same sunrise, solar noon, and sunset values.
        val forbidden = MakruhRules.buildForbiddenWindows(
            sunriseMinute = sunriseMin,
            solarNoonMinute = solarNoonMin,
            sunsetMinute = sunsetMin
        )
        val zawalMakruh = forbidden.first { it.kind == ForbiddenTimeKind.ZAWAL }
        val sunsetMakruh = forbidden.first { it.kind == ForbiddenTimeKind.SUNSET }

        val fajrMin = toMinutes(fajrHours)
        // Dhuhr begins strictly when the Zawal makruh window ends (= solar noon).
        val dhuhrMin = zawalMakruh.endMinute
        val asrMin = toMinutes(asrHours)
        // Maghrib and Iftar begin strictly at sunset (= end of the sunset makruh window),
        // computed from the exact same single sunset source as Asr's end (sunsetMakruh.startMinute).
        val maghribMin = sunsetMakruh.endMinute
        val ishaMin = if (effectiveMethod.ishaIntervalMinutes != null) {
            (maghribMin + effectiveMethod.ishaIntervalMinutes) % 1440
        } else {
            val ishaHours = hourAngleOrNull(latitude, decl, effectiveMethod.ishaAngle)?.let { transit + it }
                ?: (sunsetHours + (effectiveMethod.ishaAngle / 60.0) * nightDurationHours)
            toMinutes(ishaHours)
        }
        val sehriEndMin = ((fajrMin - 5) + 1440) % 1440
        val iftarMin = maghribMin

        return DailyPrayerSchedule(
            fajrMinute = fajrMin,
            sunriseMinute = sunriseMin,
            dhuhrMinute = dhuhrMin,
            asrMinute = asrMin,
            sunsetMinute = sunsetMin,
            maghribMinute = maghribMin,
            ishaMinute = ishaMin,
            sehriEndMinute = sehriEndMin,
            iftarMinute = iftarMin,
            forbiddenTimes = forbidden,
            timeZoneLabel = timeZoneLabel,
            appliedMethod = effectiveMethod
        )
    }

    fun computeNextWaqt(
        nowInTargetTz: Calendar,
        todaySchedule: DailyPrayerSchedule,
        tomorrowFajrMinute: Int
    ): NextWaqtInfo {
        val nowSeconds = nowInTargetTz.get(Calendar.HOUR_OF_DAY) * 3600L +
            nowInTargetTz.get(Calendar.MINUTE) * 60L +
            nowInTargetTz.get(Calendar.SECOND)

        val candidates = listOf(
            WaqtType.FAJR to todaySchedule.fajrMinute,
            WaqtType.DHUHR to todaySchedule.dhuhrMinute,
            WaqtType.ASR to todaySchedule.asrMinute,
            WaqtType.MAGHRIB to todaySchedule.maghribMinute,
            WaqtType.ISHA to todaySchedule.ishaMinute
        )

        for ((waqt, minute) in candidates) {
            val targetSec = minute * 60L
            if (targetSec > nowSeconds) {
                return NextWaqtInfo(
                    waqt = waqt,
                    targetMinuteOfDay = minute,
                    remainingSeconds = targetSec - nowSeconds,
                    isTomorrow = false
                )
            }
        }

        val tomorrowTargetSec = (1440L + tomorrowFajrMinute) * 60L
        return NextWaqtInfo(
            waqt = WaqtType.FAJR,
            targetMinuteOfDay = tomorrowFajrMinute,
            remainingSeconds = (tomorrowTargetSec - nowSeconds).coerceAtLeast(0L),
            isTomorrow = true
        )
    }

    /**
     * Returns the currently active Makruh (forbidden) prayer window if [nowInTargetTz] falls
     * inside Sunrise, Zawal, or Sunset forbidden time, or `null` otherwise.
     */
    fun getActiveForbiddenWindow(
        nowInTargetTz: Calendar,
        schedule: DailyPrayerSchedule
    ): ForbiddenTimeWindow? {
        val minuteOfDay = nowInTargetTz.get(Calendar.HOUR_OF_DAY) * 60 + nowInTargetTz.get(Calendar.MINUTE)
        return schedule.forbiddenTimes.firstOrNull { it.containsMinute(minuteOfDay) }
    }

    fun getCurrentWaqt(nowInTargetTz: Calendar, schedule: DailyPrayerSchedule): WaqtType? {
        if (getActiveForbiddenWindow(nowInTargetTz, schedule) != null) {
            return null
        }
        val minuteOfDay = nowInTargetTz.get(Calendar.HOUR_OF_DAY) * 60 + nowInTargetTz.get(Calendar.MINUTE)
        val fajrEndMinute = schedule.endMinuteFor(WaqtType.FAJR)
        val asrEndMinute = schedule.endMinuteFor(WaqtType.ASR)
        return when {
            minuteOfDay in schedule.fajrMinute until fajrEndMinute -> WaqtType.FAJR
            minuteOfDay in schedule.dhuhrMinute until schedule.asrMinute -> WaqtType.DHUHR
            minuteOfDay in schedule.asrMinute until asrEndMinute -> WaqtType.ASR
            minuteOfDay in schedule.maghribMinute until schedule.ishaMinute -> WaqtType.MAGHRIB
            minuteOfDay >= schedule.ishaMinute || minuteOfDay < schedule.fajrMinute -> WaqtType.ISHA
            else -> null
        }
    }

    fun calculateQiblaBearing(latitude: Double, longitude: Double): Float {
        val latRad = Math.toRadians(latitude)
        val kaabaLatRad = Math.toRadians(KAABA_LAT)
        val dLon = Math.toRadians(KAABA_LON - longitude)
        val y = sin(dLon) * cos(kaabaLatRad)
        val x = cos(latRad) * sin(kaabaLatRad) - sin(latRad) * cos(kaabaLatRad) * cos(dLon)
        val deg = Math.toDegrees(atan2(y, x))
        return (((deg % 360.0) + 360.0) % 360.0).toFloat()
    }

    fun distanceToKaabaKm(latitude: Double, longitude: Double): Int {
        return BangladeshiDistricts
            .haversineKm(latitude, longitude, KAABA_LAT, KAABA_LON)
            .roundToInt()
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2 * g)))
        val e = 23.439 - 0.00000036 * d

        val ra = Math.toDegrees(
            atan2(
                cos(Math.toRadians(e)) * sin(Math.toRadians(l)),
                cos(Math.toRadians(l))
            )
        ) / 15.0
        val eqT = q / 15.0 - fixHour(ra)
        val decl = Math.toDegrees(asin(sin(Math.toRadians(e)) * sin(Math.toRadians(l))))
        return decl to eqT
    }

    private fun hourAngleOrNull(latitude: Double, decl: Double, angle: Double): Double? {
        val latRad = Math.toRadians(latitude)
        val declRad = Math.toRadians(decl)
        val num = -sin(Math.toRadians(angle)) - sin(latRad) * sin(declRad)
        val den = cos(latRad) * cos(declRad)
        if (abs(den) < 1e-9) return null
        val ratio = num / den
        if (ratio <= -0.999 || ratio >= 0.999) return null
        return Math.toDegrees(acos(ratio)) / 15.0
    }

    private fun hourAngle(latitude: Double, decl: Double, angle: Double): Double {
        val latRad = Math.toRadians(latitude)
        val declRad = Math.toRadians(decl)
        val num = -sin(Math.toRadians(angle)) - sin(latRad) * sin(declRad)
        val den = cos(latRad) * cos(declRad)
        val ratio = (num / den).coerceIn(-0.9999, 0.9999)
        return Math.toDegrees(acos(ratio)) / 15.0
    }

    private fun fixAngle(a: Double): Double = (a % 360.0 + 360.0) % 360.0
    private fun fixHour(a: Double): Double = (a % 24.0 + 24.0) % 24.0

    private fun toMinutes(hours: Double): Int {
        val total = (hours * 60.0).roundToInt()
        return ((total % 1440) + 1440) % 1440
    }
}
