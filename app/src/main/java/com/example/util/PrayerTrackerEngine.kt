package com.example.util

import com.example.data.model.WaqtType
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

data class PrayerTrackerDayStatus(
    val dateKey: String,
    val dayShortBn: String,
    val dayShortEn: String,
    val dayShortHi: String,
    val prayedWaqts: Set<WaqtType>,
    val isToday: Boolean
) {
    val prayedCount: Int get() = prayedWaqts.size
    val isAllFivePrayed: Boolean get() = prayedWaqts.size == WaqtType.entries.size
    fun dayShort(lang: String): String = tr(lang, dayShortBn, dayShortEn, dayShortHi)
}

data class PrayerTrackerSummary(
    val todayDateKey: String = "",
    val todayPrayed: Set<WaqtType> = emptySet(),
    val weeklyDays: List<PrayerTrackerDayStatus> = emptyList(),
    val currentStreakDays: Int = 0
) {
    val todayPrayedCount: Int get() = todayPrayed.size
}

/**
 * Pure local Prayer Tracker engine (v1.22 Feature 1).
 * Stores per-date sets of prayed waqts as compact JSON (trimmed to last 90 days)
 * and computes today's status, 7-day weekly overview, and consecutive 5/5 streak.
 */
object PrayerTrackerEngine {
    private const val MAX_STORED_DAYS = 90

    fun dateKeyFor(calendar: Calendar): String {
        val y = calendar.get(Calendar.YEAR)
        val m = calendar.get(Calendar.MONTH) + 1
        val d = calendar.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }

    fun parseHistory(historyJson: String): Map<String, Set<WaqtType>> {
        if (historyJson.isBlank() || historyJson == "{}") return emptyMap()
        val result = linkedMapOf<String, Set<WaqtType>>()
        try {
            val obj = JSONObject(historyJson)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val dateKey = keys.next()
                val arr = obj.optJSONArray(dateKey) ?: continue
                val set = linkedSetOf<WaqtType>()
                for (i in 0 until arr.length()) {
                    val raw = arr.optString(i, "")
                    WaqtType.entries.firstOrNull { it.key == raw }?.let { set.add(it) }
                }
                if (set.isNotEmpty()) {
                    result[dateKey] = set
                }
            }
        } catch (_: Exception) {
            return emptyMap()
        }
        return result
    }

    fun serializeHistory(history: Map<String, Set<WaqtType>>): String {
        val sortedKeys = history.keys.sortedDescending().take(MAX_STORED_DAYS)
        val root = JSONObject()
        sortedKeys.forEach { dateKey ->
            val set = history[dateKey].orEmpty()
            if (set.isNotEmpty()) {
                val arr = JSONArray()
                WaqtType.entries.forEach { waqt ->
                    if (set.contains(waqt)) arr.put(waqt.key)
                }
                root.put(dateKey, arr)
            }
        }
        return root.toString()
    }

    /**
     * Toggles [waqt] on [dateKey] and returns the updated JSON along with the new checked state.
     */
    fun toggleWaqt(
        historyJson: String,
        dateKey: String,
        waqt: WaqtType
    ): Pair<String, Boolean> {
        val mutable = parseHistory(historyJson).mapValues { it.value.toMutableSet() }.toMutableMap()
        val daySet = mutable.getOrPut(dateKey) { linkedSetOf() }
        val nowChecked = if (daySet.contains(waqt)) {
            daySet.remove(waqt)
            false
        } else {
            daySet.add(waqt)
            true
        }
        if (daySet.isEmpty()) {
            mutable.remove(dateKey)
        }
        return serializeHistory(mutable) to nowChecked
    }

    fun computeSummary(
        historyJson: String,
        todayCalendar: Calendar
    ): PrayerTrackerSummary {
        val history = parseHistory(historyJson)
        val todayKey = dateKeyFor(todayCalendar)
        val todayPrayed = history[todayKey].orEmpty()

        val weekly = mutableListOf<PrayerTrackerDayStatus>()
        for (offset in -6..0) {
            val cal = (todayCalendar.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            val key = dateKeyFor(cal)
            val dow = cal.get(Calendar.DAY_OF_WEEK)
            weekly.add(
                PrayerTrackerDayStatus(
                    dateKey = key,
                    dayShortBn = shortWeekdayBn(dow),
                    dayShortEn = shortWeekdayEn(dow),
                    dayShortHi = shortWeekdayHi(dow),
                    prayedWaqts = history[key].orEmpty(),
                    isToday = offset == 0
                )
            )
        }

        // Streak counts consecutive days with all 5 prayers prayed.
        // If today already has all 5 prayed, count starts from today; otherwise from yesterday
        // so the user's active streak stays intact during the day before Isha.
        var streak = 0
        val startOffset = if (todayPrayed.size == WaqtType.entries.size) 0 else -1
        for (i in 0 until MAX_STORED_DAYS) {
            val cal = (todayCalendar.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, startOffset - i) }
            val key = dateKeyFor(cal)
            val count = history[key]?.size ?: 0
            if (count == WaqtType.entries.size) {
                streak++
            } else {
                break
            }
        }

        return PrayerTrackerSummary(
            todayDateKey = todayKey,
            todayPrayed = todayPrayed,
            weeklyDays = weekly,
            currentStreakDays = streak
        )
    }

    private fun shortWeekdayBn(dayOfWeek: Int): String = when (dayOfWeek) {
        Calendar.SATURDAY -> "শনি"
        Calendar.SUNDAY -> "রবি"
        Calendar.MONDAY -> "সোম"
        Calendar.TUESDAY -> "মঙ্গল"
        Calendar.WEDNESDAY -> "বুধ"
        Calendar.THURSDAY -> "বৃহ"
        Calendar.FRIDAY -> "শুক্র"
        else -> ""
    }

    private fun shortWeekdayEn(dayOfWeek: Int): String = when (dayOfWeek) {
        Calendar.SATURDAY -> "Sat"
        Calendar.SUNDAY -> "Sun"
        Calendar.MONDAY -> "Mon"
        Calendar.TUESDAY -> "Tue"
        Calendar.WEDNESDAY -> "Wed"
        Calendar.THURSDAY -> "Thu"
        Calendar.FRIDAY -> "Fri"
        else -> ""
    }

    private fun shortWeekdayHi(dayOfWeek: Int): String = when (dayOfWeek) {
        Calendar.SATURDAY -> "शनि"
        Calendar.SUNDAY -> "रवि"
        Calendar.MONDAY -> "सोम"
        Calendar.TUESDAY -> "मंगल"
        Calendar.WEDNESDAY -> "बुध"
        Calendar.THURSDAY -> "गुरु"
        Calendar.FRIDAY -> "शुक्र"
        else -> ""
    }
}
