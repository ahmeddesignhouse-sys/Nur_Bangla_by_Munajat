package com.example.util

import com.example.data.model.AsrMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.DailyPrayerSchedule
import java.util.Calendar
import java.util.TimeZone

data class TimetableDayRow(
    val monthIndex: Int,
    val dayOfMonth: Int,
    val schedule: DailyPrayerSchedule
)

data class TimetableMonth(
    val monthIndex: Int,
    val nameBn: String,
    val nameEn: String,
    val nameHi: String,
    val days: List<TimetableDayRow>
) {
    fun name(lang: String): String = tr(lang, nameBn, nameEn, nameHi)
}

/**
 * Computes the 12-month permanent prayer timetable (স্থায়ী ক্যালেন্ডার) strictly via
 * [PrayerTimeCalculator.calculateForDate] — zero hardcoded or typed-in schedules.
 */
object AnnualPrayerTimetableEngine {
    private val MONTHS_BN = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )
    private val MONTHS_EN = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    private val MONTHS_HI = listOf(
        "जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून",
        "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"
    )

    fun monthName(monthIndex: Int, lang: String): String {
        val idx = monthIndex.coerceIn(0, 11)
        return tr(lang, MONTHS_BN[idx], MONTHS_EN[idx], MONTHS_HI[idx])
    }

    fun computeMonth(
        year: Int,
        monthIndex: Int,
        latitude: Double,
        longitude: Double,
        asrMethod: AsrMethod,
        calculationMethod: CalculationMethod,
        timeZone: TimeZone,
        languageCode: String
    ): TimetableMonth {
        val idx = monthIndex.coerceIn(0, 11)
        val cal = Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, idx)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val rows = ArrayList<TimetableDayRow>(daysInMonth)
        for (day in 1..daysInMonth) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            val atMillis = cal.timeInMillis
            val tzHours = timeZone.getOffset(atMillis) / 3_600_000.0
            val tzLabel = PrayerTimeCalculator.formatTimeZoneLabel(timeZone, atMillis, languageCode)
            val schedule = PrayerTimeCalculator.calculateForDate(
                calendar = cal,
                latitude = latitude,
                longitude = longitude,
                asrMethod = asrMethod,
                timeZoneHours = tzHours,
                calculationMethod = calculationMethod,
                timeZoneLabel = tzLabel
            )
            rows.add(TimetableDayRow(monthIndex = idx, dayOfMonth = day, schedule = schedule))
        }
        return TimetableMonth(
            monthIndex = idx,
            nameBn = MONTHS_BN[idx],
            nameEn = MONTHS_EN[idx],
            nameHi = MONTHS_HI[idx],
            days = rows
        )
    }

    fun computeFullYear(
        year: Int,
        latitude: Double,
        longitude: Double,
        asrMethod: AsrMethod,
        calculationMethod: CalculationMethod,
        timeZone: TimeZone,
        languageCode: String
    ): List<TimetableMonth> = (0..11).map { monthIdx ->
        computeMonth(
            year = year,
            monthIndex = monthIdx,
            latitude = latitude,
            longitude = longitude,
            asrMethod = asrMethod,
            calculationMethod = calculationMethod,
            timeZone = timeZone,
            languageCode = languageCode
        )
    }
}
