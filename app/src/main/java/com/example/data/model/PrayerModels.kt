package com.example.data.model

import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.tr

enum class WaqtType(
    val key: String,
    val titleBn: String,
    val titleEn: String,
    val titleHi: String,
    val rakatInfoBn: String,
    val rakatInfoEn: String,
    val rakatInfoHi: String
) {
    FAJR("fajr", "ফজর", "Fajr", "फ़ज्र", "২ সুন্নত, ২ ফরয", "2 Sunnah, 2 Fard", "२ सुन्नत, २ फ़र्ज़"),
    DHUHR("dhuhr", "যোহর", "Dhuhr", "ज़ुहर", "৪ সুন্নত, ৪ ফরয, ২ সুন্নত, ২ নফল", "4 Sunnah, 4 Fard, 2 Sunnah, 2 Nafl", "४ सुन्नत, ४ फ़र्ज़, २ सुन्नत, २ नफ़्ल"),
    ASR("asr", "আসর", "Asr", "अस्र", "৪ সুন্নত (গাইরে মুয়াক্কাদাহ), ৪ ফরয", "4 Sunnah (Ghair Mu'akkadah), 4 Fard", "४ सुन्नत (ग़ैर मुअक्कदा), ४ फ़र्ज़"),
    MAGHRIB("maghrib", "মাগরিব", "Maghrib", "मग़रिब", "৩ ফরয, ২ সুন্নত, ২ নফল", "3 Fard, 2 Sunnah, 2 Nafl", "३ फ़र्ज़, २ सुन्नत, २ नफ़्ल"),
    ISHA("isha", "এশা", "Isha", "इशा", "৪ ফরয, ২ সুন্নত, ২ নফল, ৩ বিতর", "4 Fard, 2 Sunnah, 2 Nafl, 3 Witr", "४ फ़र्ज़, २ सुन्नत, २ नफ़्ल, ३ वित्र");

    fun title(isEnglish: Boolean): String = if (isEnglish) titleEn else titleBn
    fun title(lang: String): String = tr(lang, titleBn, titleEn, titleHi)
    fun rakatInfo(isEnglish: Boolean): String = if (isEnglish) rakatInfoEn else rakatInfoBn
    fun rakatInfo(lang: String): String = tr(lang, rakatInfoBn, rakatInfoEn, rakatInfoHi)

    companion object {
        fun fromKey(key: String): WaqtType = entries.firstOrNull { it.key == key } ?: FAJR
    }
}

enum class AsrMethod(val titleBn: String, val titleEn: String, val titleHi: String, val shadowFactor: Int) {
    HANAFI("হানাফি (বাংলাদেশ প্রচলিত)", "Hanafi (Standard in South Asia)", "हनफ़ी (दक्षिण एशिया में प्रचलित)", 2),
    SHAFI("শাফেয়ী / জমহুর", "Shafi'i / Standard", "शाफ़ई / जम्हूर", 1);

    fun title(isEnglish: Boolean): String = if (isEnglish) titleEn else titleBn
    fun title(lang: String): String = tr(lang, titleBn, titleEn, titleHi)
    fun shortTitle(isEnglish: Boolean): String = shortTitle(if (isEnglish) LANG_EN else LANG_BN)
    fun shortTitle(lang: String): String = when (this) {
        HANAFI -> tr(lang, "হানাফি", "Hanafi", "हनफ़ी")
        SHAFI -> tr(lang, "শাফেয়ী", "Shafi'i", "शाफ़ई")
    }

    companion object {
        fun safeValueOf(raw: String): AsrMethod =
            entries.firstOrNull { it.name == raw } ?: HANAFI
    }
}

enum class CalculationMethod(
    val titleBn: String,
    val titleEn: String,
    val titleHi: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMinutes: Int? = null
) {
    AUTO("অটো (দেশ ও জিপিএস অনুযায়ী)", "Auto (By Country & GPS)", "ऑटो (देश और जीपीएस के अनुसार)", 18.0, 18.0),
    BANGLADESH_KARACHI("ইসলামিক ফাউন্ডেশন / করাচি", "Islamic Foundation / Karachi", "इस्लामिक फ़ाउंडेशन / कराची", 18.0, 18.0),
    MWL("মুসলিম ওয়ার্ল্ড লীগ (MWL)", "Muslim World League (MWL)", "मुस्लिम वर्ल्ड लीग (MWL)", 18.0, 17.0),
    ISNA("উত্তর আমেরিকা (ISNA)", "ISNA (North America)", "उत्तरी अमेरिका (ISNA)", 15.0, 15.0),
    UMM_AL_QURA("উম্মুল কুরা (মক্কা)", "Umm al-Qura (Makkah)", "उम्मुल क़ुरा (मक्का)", 18.5, 0.0, ishaIntervalMinutes = 90),
    EGYPT("মিশরীয় জেনারেল অথরিটি", "Egyptian General Authority", "मिस्री जनरल अथॉरिटी", 19.5, 17.5);

    fun title(isEnglish: Boolean): String = if (isEnglish) titleEn else titleBn
    fun title(lang: String): String = tr(lang, titleBn, titleEn, titleHi)

    fun shortLabel(isEnglish: Boolean): String = shortLabel(if (isEnglish) LANG_EN else LANG_BN)

    fun shortLabel(lang: String): String = when (this) {
        AUTO -> tr(lang, "অটো", "Auto", "ऑटो")
        BANGLADESH_KARACHI -> tr(lang, "ইফা/করাচি", "Karachi/BD", "कराची/द.एशिया")
        MWL -> "MWL"
        ISNA -> "ISNA"
        UMM_AL_QURA -> tr(lang, "উম্মুল কুরা", "Umm al-Qura", "उम्मुल क़ुरा")
        EGYPT -> tr(lang, "মিশরীয়", "Egypt", "मिस्र")
    }

    companion object {
        fun safeValueOf(raw: String): CalculationMethod =
            entries.firstOrNull { it.name == raw } ?: AUTO
    }
}

enum class AdhanAlertMode(
    val titleBn: String,
    val titleEn: String,
    val titleHi: String,
    val descriptionBn: String,
    val descriptionEn: String,
    val descriptionHi: String
) {
    FULL_ADHAN(
        "পূর্ণ আযান", "Full Adhan", "पूर्ण अज़ान",
        "নির্ধারিত সময়ে আযানের সুর বাজবে", "Plays full Adhan sound at prayer time", "नमाज़ के समय पूरी अज़ान बजेगी"
    ),
    BEEP(
        "সংক্ষিপ্ত বিপ", "Short Beep", "छोटा बीप",
        "হালকা নোটিফিকেশন শব্দ বাজবে", "Plays a brief notification tone", "हल्की नोटिफ़िकेशन टोन बजेगी"
    ),
    VIBRATE(
        "ভাইব্রেশন", "Vibrate", "वाइब्रेट",
        "শব্দ ছাড়া শুধুমাত্র ভাইব্রেট হবে", "Vibrates silently without audio", "बिना आवाज़ के केवल वाइब्रेशन होगा"
    ),
    SILENT(
        "নীরব", "Silent", "साइलेंट",
        "কোনো শব্দ বা ভাইব্রেশন হবে না", "No sound or vibration", "कोई आवाज़ या वाइब्रेशन नहीं"
    );

    fun title(isEnglish: Boolean): String = if (isEnglish) titleEn else titleBn
    fun title(lang: String): String = tr(lang, titleBn, titleEn, titleHi)
    fun description(isEnglish: Boolean): String = if (isEnglish) descriptionEn else descriptionBn
    fun description(lang: String): String = tr(lang, descriptionBn, descriptionEn, descriptionHi)
    fun shortTitle(isEnglish: Boolean): String = shortTitle(if (isEnglish) LANG_EN else LANG_BN)
    fun shortTitle(lang: String): String = when (this) {
        FULL_ADHAN -> tr(lang, "আযান", "Adhan", "अज़ान")
        BEEP -> tr(lang, "বিপ", "Beep", "बीप")
        VIBRATE -> tr(lang, "ভাইব্রেট", "Vibrate", "वाइब्रेट")
        SILENT -> tr(lang, "নীরব", "Silent", "साइलेंट")
    }

    companion object {
        fun safeValueOf(raw: String): AdhanAlertMode =
            entries.firstOrNull { it.name == raw } ?: BEEP
    }
}

enum class ThemeMode(val titleBn: String, val titleEn: String, val titleHi: String) {
    SYSTEM("সিস্টেম ডিফল্ট", "System", "सिस्टम डिफ़ॉल्ट"),
    LIGHT("লাইট মোড", "Light", "लाइट मोड"),
    DARK("ডার্ক মোড", "Dark", "डार्क मोड");

    fun title(isEnglish: Boolean): String = if (isEnglish) titleEn else titleBn
    fun title(lang: String): String = tr(lang, titleBn, titleEn, titleHi)

    companion object {
        fun safeValueOf(raw: String): ThemeMode =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

enum class AccentTheme(
    val titleBn: String,
    val titleEn: String,
    val titleHi: String,
    val primaryColorHex: Long,
    val secondaryColorHex: Long
) {
    ISLAMIC_GREEN("ইসলামিক সবুজ", "Islamic Green", "इस्लामी हरा", 0xFF0B6E4FL, 0xFF9A6B16L),
    ROYAL_BLUE("রয়্যাল নীল", "Royal Blue", "रॉयल नीला", 0xFF1B4965L, 0xFFB07D20L),
    GOLD("মক্কা সোনালি", "Makkah Gold", "मक्का सुनहरा", 0xFF8C5E10L, 0xFF1F6B52L),
    MEDINA_TEAL("মদীনা টিল", "Madinah Teal", "मदीना टील", 0xFF0E6B74L, 0xFFB56E22L),
    DESERT_ROSE("মরুর গোলাপ", "Desert Rose", "रेगिस्तानी गुलाब", 0xFF8E2B44L, 0xFF8C6A23L),
    NIGHT_INDIGO("তাহাজ্জুদ বেগুনি", "Tahajjud Indigo", "तहज्जुद नील", 0xFF543C88L, 0xFFB8862DL);

    fun title(isEnglish: Boolean): String = if (isEnglish) titleEn else titleBn
    fun title(lang: String): String = tr(lang, titleBn, titleEn, titleHi)

    companion object {
        fun safeValueOf(raw: String): AccentTheme =
            entries.firstOrNull { it.name == raw } ?: ISLAMIC_GREEN
    }
}

enum class ForbiddenTimeKind(
    val shortBn: String,
    val shortEn: String,
    val shortHi: String
) {
    SUNRISE("সূর্যোদয়", "Sunrise", "सूर्योदय"),
    ZAWAL("যাওয়াল", "Zawal", "ज़वाल"),
    SUNSET("সূর্যাস্ত", "Sunset", "सूर्यास्त");

    fun shortLabel(lang: String): String = tr(lang, shortBn, shortEn, shortHi)

    fun activeForbiddenTitle(lang: String): String = tr(
        lang,
        "নিষিদ্ধ সময় ($shortBn)",
        "Forbidden Time ($shortEn)",
        "निषिद्ध समय ($shortHi)"
    )
}

data class ForbiddenTimeWindow(
    val labelBn: String,
    val labelEn: String,
    val startMinute: Int,
    val endMinute: Int,
    val labelHi: String = labelEn,
    val kind: ForbiddenTimeKind = ForbiddenTimeKind.SUNSET
) {
    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelBn
    fun label(lang: String): String = tr(lang, labelBn, labelEn, labelHi)

    fun containsMinute(minuteOfDay: Int): Boolean {
        val m = ((minuteOfDay % 1440) + 1440) % 1440
        return if (startMinute <= endMinute) {
            m in startMinute until endMinute
        } else {
            m >= startMinute || m < endMinute
        }
    }

    fun activeStateTitle(lang: String): String = kind.activeForbiddenTitle(lang)

    fun untilLabel(lang: String): String {
        val endStr = com.example.util.BanglaUtils.formatTime12h(endMinute, lang)
        return tr(lang, "$endStr পর্যন্ত", "Until $endStr", "$endStr तक")
    }
}

/**
 * Single canonical Makruh (forbidden prayer time) definition shared by ALL prayer-time,
 * waqt-boundary, UI, widget, Ramadan, and alarm calculations across the entire app.
 * All three forbidden windows derive strictly from the single astronomical sunrise,
 * solar noon, and sunset minute values computed for a given date.
 */
object MakruhRules {
    const val SUNRISE_DURATION_MINUTES: Int = 15
    const val ZAWAL_DURATION_MINUTES: Int = 10
    const val SUNSET_DURATION_MINUTES: Int = 15

    fun sunriseWindowStart(sunriseMinute: Int): Int = wrapMinute(sunriseMinute)
    fun sunriseWindowEnd(sunriseMinute: Int): Int = wrapMinute(sunriseMinute + SUNRISE_DURATION_MINUTES)

    fun zawalWindowStart(solarNoonMinute: Int): Int = wrapMinute(solarNoonMinute - ZAWAL_DURATION_MINUTES)
    fun zawalWindowEnd(solarNoonMinute: Int): Int = wrapMinute(solarNoonMinute)

    fun sunsetWindowStart(sunsetMinute: Int): Int = wrapMinute(sunsetMinute - SUNSET_DURATION_MINUTES)
    fun sunsetWindowEnd(sunsetMinute: Int): Int = wrapMinute(sunsetMinute)

    fun buildForbiddenWindows(
        sunriseMinute: Int,
        solarNoonMinute: Int,
        sunsetMinute: Int
    ): List<ForbiddenTimeWindow> = listOf(
        ForbiddenTimeWindow(
            labelBn = "সূর্যোদয়ের নিষিদ্ধ সময়",
            labelEn = "Sunrise Forbidden Time",
            startMinute = sunriseWindowStart(sunriseMinute),
            endMinute = sunriseWindowEnd(sunriseMinute),
            labelHi = "सूर्योदय का मकरूह (निषिद्ध) समय",
            kind = ForbiddenTimeKind.SUNRISE
        ),
        ForbiddenTimeWindow(
            labelBn = "দ্বিপ্রহর (যাওয়াল) নিষিদ্ধ সময়",
            labelEn = "Solar Noon (Zawal) Forbidden",
            startMinute = zawalWindowStart(solarNoonMinute),
            endMinute = zawalWindowEnd(solarNoonMinute),
            labelHi = "ज़वाल (दोपहर) का मकरूह समय",
            kind = ForbiddenTimeKind.ZAWAL
        ),
        ForbiddenTimeWindow(
            labelBn = "সূর্যাস্তের নিষিদ্ধ সময়",
            labelEn = "Sunset Forbidden Time",
            startMinute = sunsetWindowStart(sunsetMinute),
            endMinute = sunsetWindowEnd(sunsetMinute),
            labelHi = "सूर्यास्त का मकरूह (निषिद्ध) समय",
            kind = ForbiddenTimeKind.SUNSET
        )
    )

    private fun wrapMinute(minute: Int): Int = ((minute % 1440) + 1440) % 1440
}

data class DailyPrayerSchedule(
    val fajrMinute: Int,
    val sunriseMinute: Int,
    val dhuhrMinute: Int,
    val asrMinute: Int,
    val sunsetMinute: Int,
    val maghribMinute: Int,
    val ishaMinute: Int,
    val sehriEndMinute: Int,
    val iftarMinute: Int,
    val forbiddenTimes: List<ForbiddenTimeWindow>,
    val timeZoneLabel: String = "GMT+6",
    val appliedMethod: CalculationMethod = CalculationMethod.BANGLADESH_KARACHI,
    val ishaEndMinute: Int = fajrMinute
) {
    fun appliedMethodTitle(isEnglish: Boolean): String = appliedMethod.title(isEnglish)
    fun appliedMethodTitle(lang: String): String = appliedMethod.title(lang)

    val sunriseMakruhWindow: ForbiddenTimeWindow?
        get() = forbiddenTimes.firstOrNull { it.kind == ForbiddenTimeKind.SUNRISE }

    val zawalMakruhWindow: ForbiddenTimeWindow?
        get() = forbiddenTimes.firstOrNull { it.kind == ForbiddenTimeKind.ZAWAL }

    val sunsetMakruhWindow: ForbiddenTimeWindow?
        get() = forbiddenTimes.firstOrNull { it.kind == ForbiddenTimeKind.SUNSET }

    /**
     * Exact start minute of the sunset makruh window derived from the single [MakruhRules]
     * definition and the single [sunsetMinute] source. Asr MUST end here so a prayer window
     * never overlaps a forbidden time.
     */
    val sunsetMakruhStartMinute: Int
        get() = sunsetMakruhWindow?.startMinute ?: MakruhRules.sunsetWindowStart(sunsetMinute)

    fun minuteFor(waqt: WaqtType): Int = when (waqt) {
        WaqtType.FAJR -> fajrMinute
        WaqtType.DHUHR -> dhuhrMinute
        WaqtType.ASR -> asrMinute
        WaqtType.MAGHRIB -> maghribMinute
        WaqtType.ISHA -> ishaMinute
    }

    fun endMinuteFor(waqt: WaqtType): Int = when (waqt) {
        WaqtType.FAJR -> sunriseMakruhWindow?.startMinute ?: sunriseMinute
        WaqtType.DHUHR -> asrMinute
        WaqtType.ASR -> sunsetMakruhStartMinute
        WaqtType.MAGHRIB -> ishaMinute
        WaqtType.ISHA -> ishaEndMinute
    }
}

data class NextWaqtInfo(
    val waqt: WaqtType,
    val targetMinuteOfDay: Int,
    val remainingSeconds: Long,
    val isTomorrow: Boolean
)

enum class AdhanVoice(
    val titleBn: String,
    val titleEn: String,
    val titleHi: String,
    val shortTitleBn: String,
    val shortTitleEn: String,
    val shortTitleHi: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val subtitleHi: String,
    val isFullAdhan: Boolean
) {
    MAKKAH(
        titleBn = "মক্কা আযান (মসজিদুল হারাম)",
        titleEn = "Makkah Adhan (Masjid al-Haram)",
        titleHi = "मक्का अज़ान (मस्जिद अल-हराम)",
        shortTitleBn = "মক্কা (পূর্ণ)",
        shortTitleEn = "Makkah Full",
        shortTitleHi = "मक्का (पूर्ण)",
        subtitleBn = "পূর্ণ অফলাইন মক্কা আযান (প্রায় ৩.৫ মিনিট)",
        subtitleEn = "Full offline Makkah Masjid al-Haram Adhan (~3.5 min)",
        subtitleHi = "पूर्ण ऑफ़लाइन मक्का मस्जिद अल-हराम अज़ान (~३.५ मिनट)",
        isFullAdhan = true
    ),
    MADINAH(
        titleBn = "মদীনা আযান (মসজিদে নববী)",
        titleEn = "Madinah Adhan (Masjid an-Nabawi)",
        titleHi = "मदीना अज़ान (मस्जिद अन-नबवी)",
        shortTitleBn = "মদীনা (পূর্ণ)",
        shortTitleEn = "Madinah Full",
        shortTitleHi = "मदीना (पूर्ण)",
        subtitleBn = "পূর্ণ অফলাইন মদীনা আযান (প্রায় ৩.৫ মিনিট)",
        subtitleEn = "Full offline Madinah Masjid an-Nabawi Adhan (~3.5 min)",
        subtitleHi = "पूर्ण ऑफ़लाइन मदीना मस्जिद अन-नबवी अज़ान (~३.५ मिनट)",
        isFullAdhan = true
    ),
    AL_AQSA(
        titleBn = "আল-আকসা আযান (পূর্ণ)",
        titleEn = "Al-Aqsa Adhan (Full)",
        titleHi = "अल-अक़्सा अज़ान (पूर्ण)",
        shortTitleBn = "আল-আকসা",
        shortTitleEn = "Al-Aqsa Full",
        shortTitleHi = "अल-अक़्सा",
        subtitleBn = "পূর্ণ অফলাইন মসজিদুল আকসা আযান (প্রায় ৩ মিনিট)",
        subtitleEn = "Full offline Masjid al-Aqsa Adhan (~3 min)",
        subtitleHi = "पूर्ण ऑफ़लाइन मस्जिद अल-अक़्सा अज़ान (~३ मिनट)",
        isFullAdhan = true
    ),
    ADHAN_TONE(
        titleBn = "ক্লাসিক আযান টোন (অফলাইন)",
        titleEn = "Classic Adhan Tone (Offline)",
        titleHi = "क्लासिक अज़ान टोन (ऑफ़लाइन)",
        shortTitleBn = "আযান টোন",
        shortTitleEn = "Adhan Tone",
        shortTitleHi = "अज़ान टोन",
        subtitleBn = "অ্যাপে সংযুক্ত সংক্ষিপ্ত আযান সুর (অফলাইন)",
        subtitleEn = "Bundled short Adhan chime recording (offline)",
        subtitleHi = "ऐप में संलग्न संक्षिप्त अज़ान सुर (ऑफ़लाइन)",
        isFullAdhan = true
    ),
    SHORT_BEEP(
        titleBn = "সংক্ষিপ্ত নোটিফিকেশন বিপ",
        titleEn = "Short Notification Beep",
        titleHi = "संक्षिप्त नोटिफ़िकेशन बीप",
        shortTitleBn = "বিপ",
        shortTitleEn = "Beep",
        shortTitleHi = "बीप",
        subtitleBn = "আযান ছাড়া হালকা সিস্টেম নোটিফিকেশন শব্দ",
        subtitleEn = "Brief notification tone without Adhan",
        subtitleHi = "अज़ान के बिना हल्की नोटिफ़िकेशन टोन",
        isFullAdhan = false
    ),
    SILENT_VIBRATE(
        titleBn = "নীরব / শুধু ভাইব্রেশন",
        titleEn = "Silent / Vibration Only",
        titleHi = "साइलेंट / केवल वाइब्रेशन",
        shortTitleBn = "ভাইব্রেট",
        shortTitleEn = "Vibrate",
        shortTitleHi = "वाइब्रेट",
        subtitleBn = "শব্দ ছাড়া শুধুমাত্র ভাইব্রেশন ও নোটিফিকেশন",
        subtitleEn = "Vibration & notification without sound",
        subtitleHi = "आवाज़ के बिना केवल वाइब्रेशन और नोटिफ़िकेशन",
        isFullAdhan = false
    );

    fun title(isEnglish: Boolean): String = if (isEnglish) titleEn else titleBn
    fun title(lang: String): String = tr(lang, titleBn, titleEn, titleHi)
    fun shortTitle(isEnglish: Boolean): String = if (isEnglish) shortTitleEn else shortTitleBn
    fun shortTitle(lang: String): String = tr(lang, shortTitleBn, shortTitleEn, shortTitleHi)
    fun subtitle(isEnglish: Boolean): String = if (isEnglish) subtitleEn else subtitleBn
    fun subtitle(lang: String): String = tr(lang, subtitleBn, subtitleEn, subtitleHi)

    fun toLegacyAlertMode(enabled: Boolean): AdhanAlertMode {
        if (!enabled) return AdhanAlertMode.SILENT
        return when (this) {
            MAKKAH, MADINAH, AL_AQSA, ADHAN_TONE -> AdhanAlertMode.FULL_ADHAN
            SHORT_BEEP -> AdhanAlertMode.BEEP
            SILENT_VIBRATE -> AdhanAlertMode.VIBRATE
        }
    }

    companion object {
        /**
         * Returns ONLY the azan audio recordings already bundled in res/raw/
         * (adhan_makkah.mp3, adhan_madinah.mp3, adhan_alaqsa.mp3, adhan_tone.wav).
         * Never downloads external/copyrighted audio.
         */
        fun bundledRecordings(): List<AdhanVoice> = listOf(MAKKAH, MADINAH, AL_AQSA, ADHAN_TONE)

        fun safeValueOf(raw: String?): AdhanVoice =
            entries.firstOrNull { it.name == raw } ?: MAKKAH

        fun fromLegacyMode(mode: AdhanAlertMode): AdhanVoice = when (mode) {
            AdhanAlertMode.FULL_ADHAN -> MAKKAH
            AdhanAlertMode.BEEP -> SHORT_BEEP
            AdhanAlertMode.VIBRATE -> SILENT_VIBRATE
            AdhanAlertMode.SILENT -> SILENT_VIBRATE
        }
    }
}

data class PerPrayerAlertSetting(
    val enabled: Boolean = true,
    val voice: AdhanVoice = AdhanVoice.MAKKAH,
    val reminderMinutesBefore: Int = 15
) {
    val legacyAlertMode: AdhanAlertMode
        get() = voice.toLegacyAlertMode(enabled)
}

data class WaqtAlertConfig(
    val fajr: AdhanAlertMode = AdhanAlertMode.FULL_ADHAN,
    val dhuhr: AdhanAlertMode = AdhanAlertMode.FULL_ADHAN,
    val asr: AdhanAlertMode = AdhanAlertMode.FULL_ADHAN,
    val maghrib: AdhanAlertMode = AdhanAlertMode.FULL_ADHAN,
    val isha: AdhanAlertMode = AdhanAlertMode.FULL_ADHAN,
    val prePrayerMinutes: Int = 15,
    val fajrSetting: PerPrayerAlertSetting = PerPrayerAlertSetting(true, AdhanVoice.MAKKAH, 15),
    val dhuhrSetting: PerPrayerAlertSetting = PerPrayerAlertSetting(true, AdhanVoice.MADINAH, 10),
    val asrSetting: PerPrayerAlertSetting = PerPrayerAlertSetting(true, AdhanVoice.AL_AQSA, 10),
    val maghribSetting: PerPrayerAlertSetting = PerPrayerAlertSetting(true, AdhanVoice.MAKKAH, 5),
    val ishaSetting: PerPrayerAlertSetting = PerPrayerAlertSetting(true, AdhanVoice.MADINAH, 15)
) {
    fun settingFor(waqt: WaqtType): PerPrayerAlertSetting = when (waqt) {
        WaqtType.FAJR -> fajrSetting
        WaqtType.DHUHR -> dhuhrSetting
        WaqtType.ASR -> asrSetting
        WaqtType.MAGHRIB -> maghribSetting
        WaqtType.ISHA -> ishaSetting
    }

    fun modeFor(waqt: WaqtType): AdhanAlertMode = settingFor(waqt).legacyAlertMode
}
