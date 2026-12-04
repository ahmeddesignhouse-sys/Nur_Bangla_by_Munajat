package com.example.util

import com.example.data.model.WaqtType
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

data class JamaatTimesConfig(
    val mosqueName: String = "",
    val timesByWaqtMinute: Map<WaqtType, Int> = emptyMap()
) {
    fun minuteFor(waqt: WaqtType): Int? = timesByWaqtMinute[waqt]
    val hasAnyKnownTime: Boolean get() = timesByWaqtMinute.isNotEmpty()
}

data class ActiveJamaatReminder(
    val waqt: WaqtType,
    val jamaatMinuteOfDay: Int,
    val minutesRemaining: Int,
    val mosqueName: String
)

data class ScheduledJamaatAlarm(
    val waqt: WaqtType,
    val jamaatMinuteOfDay: Int,
    val triggerAtMillis: Long,
    val mosqueName: String
)

/**
 * Pure Jamaat Reminder engine (v1.22 Feature 2).
 * Fires 5 minutes before each known jamaat time following the existing prayer-notification pattern:
 * "{Prayer} জামাত ৫ মিনিট পর — ..."
 * Any waqt with no known jamaat time is skipped silently.
 */
object JamaatReminderEngine {
    const val LEAD_MINUTES: Int = 5

    fun parseConfig(json: String): JamaatTimesConfig {
        if (json.isBlank() || json == "{}") return JamaatTimesConfig()
        return try {
            val obj = JSONObject(json)
            val mosqueName = obj.optString("mosqueName", "").trim()
            val timesObj = obj.optJSONObject("times") ?: obj
            val map = linkedMapOf<WaqtType, Int>()
            WaqtType.entries.forEach { waqt ->
                if (timesObj.has(waqt.key) && !timesObj.isNull(waqt.key)) {
                    val raw = timesObj.optInt(waqt.key, -1)
                    if (raw in 0..1439) {
                        map[waqt] = raw
                    }
                }
            }
            JamaatTimesConfig(mosqueName = mosqueName, timesByWaqtMinute = map)
        } catch (_: Exception) {
            JamaatTimesConfig()
        }
    }

    fun serializeConfig(config: JamaatTimesConfig): String {
        val root = JSONObject()
        if (config.mosqueName.isNotBlank()) {
            root.put("mosqueName", config.mosqueName.trim())
        }
        val times = JSONObject()
        config.timesByWaqtMinute.forEach { (waqt, minute) ->
            if (minute in 0..1439) {
                times.put(waqt.key, minute)
            }
        }
        root.put("times", times)
        return root.toString()
    }

    /**
     * Parses a user-entered time string (e.g. "05:15", "5:15 AM", "1:30 PM", "13:30", "৫:১৫")
     * into minutes since midnight [0..1439], or null if blank/invalid.
     */
    fun parseTimeToMinuteOfDay(rawInput: String): Int? {
        val cleaned = normalizeDigitsToAscii(rawInput).trim().uppercase(Locale.US)
        if (cleaned.isEmpty()) return null
        val isPm = cleaned.contains("PM")
        val isAm = cleaned.contains("AM")
        val timePart = cleaned
            .replace("AM", "")
            .replace("PM", "")
            .trim()
        val parts = timePart.split(":")
        if (parts.size != 2) return null
        var hour = parts[0].trim().toIntOrNull() ?: return null
        val minute = parts[1].trim().toIntOrNull() ?: return null
        if (minute !in 0..59) return null
        if (isAm || isPm) {
            if (hour !in 1..12) return null
            hour = when {
                isAm && hour == 12 -> 0
                isPm && hour < 12 -> hour + 12
                else -> hour
            }
        } else {
            if (hour !in 0..23) return null
        }
        return hour * 60 + minute
    }

    fun formatTitle(waqt: WaqtType, languageCode: String): String {
        val lang = normalizeLanguageCode(languageCode)
        return tr(
            lang,
            "${waqt.titleBn} জামাত ৫ মিনিট পর",
            "${waqt.titleEn} Jamaat in 5 minutes",
            "${waqt.titleHi} जमात ५ मिनट बाद"
        )
    }

    /**
     * Formats the exact announcement line following the existing prayer-notification pattern:
     * "{Prayer} জামাত ৫ মিনিট পর — {time} ({mosque})। মসজিদে রওনা দিন।"
     */
    fun formatAnnouncement(
        waqt: WaqtType,
        jamaatMinuteOfDay: Int,
        mosqueName: String,
        languageCode: String
    ): String {
        val lang = normalizeLanguageCode(languageCode)
        val timeStr = BanglaUtils.formatTime12h(jamaatMinuteOfDay, lang)
        val mosquePart = if (mosqueName.isNotBlank()) " (${mosqueName.trim()})" else ""
        return tr(
            lang,
            "${waqt.titleBn} জামাত ৫ মিনিট পর — $timeStr$mosquePart। মসজিদে রওনা দিন।",
            "${waqt.titleEn} Jamaat in 5 minutes — $timeStr$mosquePart. Head to the mosque.",
            "${waqt.titleHi} जमात ५ मिनट बाद — $timeStr$mosquePart। मस्जिद के लिए निकलें।"
        )
    }

    /**
     * Returns an [ActiveJamaatReminder] if any waqt with a known jamaat time is within
     * [1..LEAD_MINUTES] minutes from [now]. Waqts without a known jamaat time are skipped silently.
     */
    fun findActiveReminder(
        now: Calendar,
        config: JamaatTimesConfig
    ): ActiveJamaatReminder? {
        if (!config.hasAnyKnownTime) return null
        val nowMinute = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        var best: ActiveJamaatReminder? = null
        WaqtType.entries.forEach { waqt ->
            val jamaatMin = config.minuteFor(waqt) ?: return@forEach
            val diff = jamaatMin - nowMinute
            if (diff in 1..LEAD_MINUTES) {
                if (best == null || diff < best!!.minutesRemaining) {
                    best = ActiveJamaatReminder(
                        waqt = waqt,
                        jamaatMinuteOfDay = jamaatMin,
                        minutesRemaining = diff,
                        mosqueName = config.mosqueName
                    )
                }
            }
        }
        return best
    }

    /**
     * Plans the next 5-minute-before Jamaat alarm for every waqt that has a known jamaat time.
     * Any waqt without a known jamaat time is skipped silently.
     */
    fun planAlarms(
        config: JamaatTimesConfig,
        now: Calendar
    ): List<ScheduledJamaatAlarm> {
        if (!config.hasAnyKnownTime) return emptyList()
        val nowMillis = now.timeInMillis
        val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val planned = mutableListOf<ScheduledJamaatAlarm>()

        WaqtType.entries.forEach { waqt ->
            val jamaatMin = config.minuteFor(waqt) ?: return@forEach
            val todayJamaat = (now.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, jamaatMin / 60)
                set(Calendar.MINUTE, jamaatMin % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val todayReminderMillis = todayJamaat.timeInMillis - LEAD_MINUTES * 60_000L
            val triggerMillis = if (todayReminderMillis > nowMillis) {
                todayReminderMillis
            } else {
                val tomorrowJamaat = (tomorrow.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, jamaatMin / 60)
                    set(Calendar.MINUTE, jamaatMin % 60)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                tomorrowJamaat.timeInMillis - LEAD_MINUTES * 60_000L
            }
            planned.add(
                ScheduledJamaatAlarm(
                    waqt = waqt,
                    jamaatMinuteOfDay = jamaatMin,
                    triggerAtMillis = triggerMillis,
                    mosqueName = config.mosqueName
                )
            )
        }
        return planned
    }

    private fun normalizeDigitsToAscii(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val mapped = when (ch) {
                in '০'..'৯' -> ('0'.code + (ch.code - '০'.code)).toChar()
                in '०'..'९' -> ('0'.code + (ch.code - '०'.code)).toChar()
                in '٠'..'٩' -> ('0'.code + (ch.code - '٠'.code)).toChar()
                else -> ch
            }
            sb.append(mapped)
        }
        return sb.toString()
    }
}
