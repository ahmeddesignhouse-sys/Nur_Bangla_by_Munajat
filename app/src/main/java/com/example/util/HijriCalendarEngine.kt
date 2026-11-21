package com.example.util

import java.util.Calendar
import java.util.TimeZone

data class HijriDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..30
)

data class GregorianDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
)

data class IslamicEvent(
    val id: String,
    val hijriMonth: Int, // 1..12
    val hijriDay: Int,   // 1..30
    val titleBn: String,
    val titleEn: String,
    val titleHi: String,
    val descriptionBn: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val isMajorEid: Boolean = false
) {
    fun title(isEnglish: Boolean): String = if (isEnglish) titleEn else titleBn
    fun title(lang: String): String = tr(lang, titleBn, titleEn, titleHi)
    fun description(isEnglish: Boolean): String = if (isEnglish) descriptionEn else descriptionBn
    fun description(lang: String): String = tr(lang, descriptionBn, descriptionEn, descriptionHi)
}

data class HijriMonthDayCell(
    val hijriDate: HijriDate,
    val gregorianDate: GregorianDate,
    val dayOfWeek: Int, // 0 = Sunday .. 6 = Saturday
    val isToday: Boolean,
    val events: List<IslamicEvent>
)

data class HijriEventOccurrence(
    val event: IslamicEvent,
    val hijriDate: HijriDate,
    val gregorianDate: GregorianDate
)

/**
 * Bidirectional Tabular/Kuwaiti Islamic Calendar engine with moon-sighting day adjustment (-1, 0, +1).
 */
object HijriCalendarEngine {

    val hijriMonthsBn = listOf(
        "মুহররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি", "জমাদিউল আউয়াল", "জমাদিউস সানি",
        "রজব", "শাবান", "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ"
    )

    val hijriMonthsEn = listOf(
        "Muharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani", "Jumada al-Awwal", "Jumada al-Thani",
        "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    val hijriMonthsHi = listOf(
        "मुहर्रम", "सफ़र", "रबीउल अव्वल", "रबीउस सानी", "जमादिउल अव्वल", "जमादिउस सानी",
        "रजब", "शाबान", "रमज़ान", "शव्वाल", "ज़िलक़ादा", "ज़िलहिज्जा"
    )

    val shortGregorianMonthsBn = listOf(
        "জানু", "ফেব্রু", "মার্চ", "এপ্রি", "মে", "জুন",
        "জুলা", "আগ", "সেপ্টে", "অক্টো", "নভে", "ডিসে"
    )

    val shortGregorianMonthsEn = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    val shortGregorianMonthsHi = listOf(
        "जन", "फ़र", "मार्च", "अप्रै", "मई", "जून",
        "जुला", "अग", "सितं", "अक्टू", "नवं", "दिसं"
    )

    val fullGregorianMonthsBn = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    val fullGregorianMonthsEn = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    val fullGregorianMonthsHi = listOf(
        "जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून",
        "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"
    )

    val shortWeekdaysBn = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")
    val shortWeekdaysEn = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    val shortWeekdaysHi = listOf("रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि")

    fun shortWeekdays(lang: String): List<String> = when (normalizeLanguageCode(lang)) {
        LANG_BN -> shortWeekdaysBn
        LANG_HI -> shortWeekdaysHi
        else -> shortWeekdaysEn
    }

    val ISLAMIC_EVENTS: List<IslamicEvent> = listOf(
        IslamicEvent(
            id = "islamic_new_year",
            hijriMonth = 1,
            hijriDay = 1,
            titleBn = "হিজরি নববর্ষ",
            titleEn = "Islamic New Year",
            titleHi = "हिजरी नव वर्ष",
            descriptionBn = "মুহররম মাসের প্রথম দিন — ইসলামী হিজরি সনের সূচনা।",
            descriptionEn = "First day of Muharram marking the start of the new Islamic Hijri year.",
            descriptionHi = "मुहर्रम महीने का पहला दिन — नए इस्लामी हिजरी वर्ष की शुरुआत।"
        ),
        IslamicEvent(
            id = "ashura",
            hijriMonth = 1,
            hijriDay = 10,
            titleBn = "পবিত্র আশুরা",
            titleEn = "Day of Ashura",
            titleHi = "यौम-ए-आशूरा",
            descriptionBn = "১০ই মুহররম — নফল রোজা ও ইবাদতের অত্যন্ত ফজিলতপূর্ণ দিন।",
            descriptionEn = "10th of Muharram — a blessed day of fasting and remembrance.",
            descriptionHi = "१० मुहर्रम — नफ़्ल रोज़े और इबादत का अत्यंत फ़ज़ीलत वाला दिन।"
        ),
        IslamicEvent(
            id = "miladunnabi",
            hijriMonth = 3,
            hijriDay = 12,
            titleBn = "ঈদে মিলাদুন্নবী (ﷺ)",
            titleEn = "Prophet's Birthday (Eid-e-Miladunnabi)",
            titleHi = "ईद-ए-मिलादुन्नबी (ﷺ)",
            descriptionBn = "১২ই রবিউল আউয়াল — মহানবী হযরত মুহাম্মদ (ﷺ)-এর জন্ম ও সীরাত স্মরণের দিন।",
            descriptionEn = "12th of Rabi al-Awwal — commemorating the birth and life of Prophet Muhammad (PBUH).",
            descriptionHi = "१२ रबीउल अव्वल — पैग़म्बर मुहम्मद (ﷺ) के जन्म और सीरत को याद करने का दिन।"
        ),
        IslamicEvent(
            id = "shab_e_meraj",
            hijriMonth = 7,
            hijriDay = 27,
            titleBn = "শবে মেরাজ",
            titleEn = "Shab-e-Meraj (Isra & Mi'raj)",
            titleHi = "शब-ए-मेराज (इस्रा व मेराज)",
            descriptionBn = "২৭শে রজব — মহানবী (ﷺ)-এর পবিত্র ইসরা ও মেরাজ এবং পাঁচ ওয়াক্ত নামাজ ফরজ হওয়ার স্মরণীয় রজনী।",
            descriptionEn = "27th of Rajab — Night Journey and Ascension of the Prophet (PBUH) when five daily prayers were prescribed.",
            descriptionHi = "२७ रजब — पैग़म्बर (ﷺ) की इस्रा व मेराज और पाँच वक़्त की नमाज़ फ़र्ज़ होने की मुबारक रात।"
        ),
        IslamicEvent(
            id = "shab_e_barat",
            hijriMonth = 8,
            hijriDay = 15,
            titleBn = "শবে বরাত",
            titleEn = "Shab-e-Barat (Mid-Sha'ban)",
            titleHi = "शब-ए-बरात (१५ शाबान)",
            descriptionBn = "১৫ই শাবান — ক্ষমা প্রার্থনা, তওবা ও নফল ইবাদতের বরকতময় রজনী।",
            descriptionEn = "15th of Sha'ban — Night of Forgiveness, repentance, and prayer.",
            descriptionHi = "१५ शाबान — मग़फ़िरत, तौबा और नफ़्ल इबादत की बरकत भरी रात।"
        ),
        IslamicEvent(
            id = "ramadan_start",
            hijriMonth = 9,
            hijriDay = 1,
            titleBn = "পবিত্র রমজান শুরু",
            titleEn = "Ramadan Begins",
            titleHi = "पवित्र रमज़ान शुरू",
            descriptionBn = "১লা রমজান — রহমত, মাগফিরাত ও নাজাতের পবিত্র সিয়াম সাধনার মাস শুরু।",
            descriptionEn = "1st of Ramadan — start of the sacred month of fasting, Quran, and mercy.",
            descriptionHi = "१ रमज़ान — रहमत, मग़फ़िरत और रोज़ों के मुबारक महीने की शुरुआत।",
            isMajorEid = true
        ),
        IslamicEvent(
            id = "shab_e_qadr",
            hijriMonth = 9,
            hijriDay = 27,
            titleBn = "সম্ভাব্য শবে কদর",
            titleEn = "Laylatul Qadr (27th Night)",
            titleHi = "शब-ए-क़द्र (२७वीं रात)",
            descriptionBn = "২৭শে রমজান — হাজার মাসের চেয়েও উত্তম মহিমান্বিত রজনী।",
            descriptionEn = "27th of Ramadan — the Night of Decree, better than a thousand months.",
            descriptionHi = "२७ रमज़ान — हज़ार महीनों से बेहतर बरकत वाली रात।"
        ),
        IslamicEvent(
            id = "eid_ul_fitr",
            hijriMonth = 10,
            hijriDay = 1,
            titleBn = "ঈদুল ফিতর",
            titleEn = "Eid-ul-Fitr",
            titleHi = "ईद-उल-फ़ित्र",
            descriptionBn = "১লা শাওয়াল — রমজানের সিয়াম সাধনা শেষে মুসলিম উম্মাহর আনন্দ উৎসব।",
            descriptionEn = "1st of Shawwal — Festival of Breaking the Fast celebrating the completion of Ramadan.",
            descriptionHi = "१ शव्वाल — रमज़ान के रोज़ों के बाद मुस्लिम उम्मत की ख़ुशी का त्योहार।",
            isMajorEid = true
        ),
        IslamicEvent(
            id = "hajj_tarwiyah",
            hijriMonth = 12,
            hijriDay = 8,
            titleBn = "হজের প্রথম দিন (তারবিয়াহ)",
            titleEn = "Hajj Begins (Day of Tarwiyah)",
            titleHi = "हज का पहला दिन (तरविया)",
            descriptionBn = "৮ই জিলহজ — হাজীগণ মিনায় অবস্থানের মাধ্যমে পবিত্র হজের আনুষ্ঠানিকতা শুরু করেন।",
            descriptionEn = "8th of Dhu al-Hijjah — Pilgrims depart for Mina as the rituals of Hajj begin.",
            descriptionHi = "८ ज़िलहिज्जा — हाजी मीना में ठहरकर हज के अरकान शुरू करते हैं।"
        ),
        IslamicEvent(
            id = "hajj_arafah",
            hijriMonth = 12,
            hijriDay = 9,
            titleBn = "পবিত্র আরাফাহ দিবস (হজ)",
            titleEn = "Day of Arafah (Hajj)",
            titleHi = "यौम-ए-अराफ़ा (हज)",
            descriptionBn = "৯ই জিলহজ — হজের প্রধান রুকন আরাফাতের ময়দানে অবস্থান এবং গাইরে হাজীদের জন্য ফজিলতপূর্ণ রোজা।",
            descriptionEn = "9th of Dhu al-Hijjah — Standing at Arafah, the pinnacle of Hajj; fasting is highly recommended for non-pilgrims.",
            descriptionHi = "९ ज़िलहिज्जा — अराफ़ात में वुक़ूफ़ (हज का मुख्य रुकन) और ग़ैर-हाजियों के लिए फ़ज़ीलत वाला रोज़ा।"
        ),
        IslamicEvent(
            id = "eid_ul_adha",
            hijriMonth = 12,
            hijriDay = 10,
            titleBn = "ঈদুল আযহা (কোরবানির ঈদ)",
            titleEn = "Eid-ul-Adha",
            titleHi = "ईद-उल-अज़हा (बकरीद)",
            descriptionBn = "১০ই জিলহজ — মহান ত্যাগ ও কোরবানির মহিমান্বিত ঈদ এবং হজের গুরুত্বপূর্ণ দিন।",
            descriptionEn = "10th of Dhu al-Hijjah — Festival of Sacrifice commemorating Prophet Ibrahim's devotion.",
            descriptionHi = "१० ज़िलहिज्जा — हज़रत इब्राहीम (अ.स.) की क़ुर्बानी की याद में ईद-उल-अज़हा।",
            isMajorEid = true
        ),
        IslamicEvent(
            id = "hajj_tashriq_1",
            hijriMonth = 12,
            hijriDay = 11,
            titleBn = "আইয়ামে তাশরিক (হজের দিন)",
            titleEn = "Days of Tashriq (Hajj Day 4)",
            titleHi = "अय्याम-ए-तशरीक़ (हज दिन ४)",
            descriptionBn = "১১ই জিলহজ — মিনায় অবস্থান, কঙ্কর নিক্ষেপ ও তাকবীরে তাশরিকের দিন।",
            descriptionEn = "11th of Dhu al-Hijjah — Days of Tashriq in Mina and ongoing Hajj rituals.",
            descriptionHi = "११ ज़िलहिज्जा — मीना में क़ियाम, रमी और तकबीर-ए-तशरीक़ का दिन।"
        ),
        IslamicEvent(
            id = "hajj_tashriq_2",
            hijriMonth = 12,
            hijriDay = 12,
            titleBn = "আইয়ামে তাশরিক (হজের দিন)",
            titleEn = "Days of Tashriq (Hajj Day 5)",
            titleHi = "अय्याम-ए-तशरीक़ (हज दिन ५)",
            descriptionBn = "১২ই জিলহজ — কোরবানি ও হজের তাশরিক দিবস।",
            descriptionEn = "12th of Dhu al-Hijjah — Second day of Tashriq during Hajj.",
            descriptionHi = "१२ ज़िलहिज्जा — क़ुर्बानी और हज का दूसरा तशरीक़ दिन।"
        ),
        IslamicEvent(
            id = "hajj_tashriq_3",
            hijriMonth = 12,
            hijriDay = 13,
            titleBn = "আইয়ামে তাশরিক শেষ দিন (হজ)",
            titleEn = "Final Day of Tashriq (Hajj)",
            titleHi = "अय्याम-ए-तशरीक़ का अंतिम दिन (हज)",
            descriptionBn = "১৩ই জিলহজ — আইয়ামে তাশরিক ও হজের আনুষ্ঠানিক সমাপ্তি দিন।",
            descriptionEn = "13th of Dhu al-Hijjah — Final day of Tashriq concluding the days of Hajj.",
            descriptionHi = "१३ ज़िलहिज्जा — अय्याम-ए-तशरीक़ और हज का समापन दिन।"
        )
    )

    fun gregorianToJdn(year: Int, month: Int, day: Int): Long {
        val a = (14L - month) / 12L
        val y = year + 4800L - a
        val m = month + 12L * a - 3L
        return day + (153L * m + 2L) / 5L + 365L * y + y / 4L - y / 100L + y / 400L - 32045L
    }

    fun jdnToGregorian(jdn: Long): GregorianDate {
        val a = jdn + 32044L
        val b = (4L * a + 3L) / 146097L
        val c = a - (146097L * b) / 4L
        val d = (4L * c + 3L) / 1461L
        val e = c - (1461L * d) / 4L
        val m = (5L * e + 2L) / 153L
        val day = (e - (153L * m + 2L) / 5L + 1L).toInt()
        val month = (m + 3L - 12L * (m / 10L)).toInt()
        val year = (100L * b + d - 4800L + m / 10L).toInt()
        return GregorianDate(year = year, month = month, day = day)
    }

    fun hijriToJdn(year: Int, month: Int, day: Int): Long {
        val y = year.toLong()
        val m = month.toLong()
        val d = day.toLong()
        return ((11L * y + 3L) / 30L) + 354L * y + 30L * m - ((m - 1L) / 2L) + d + 1948440L - 385L
    }

    fun jdnToHijri(jdn: Long): HijriDate {
        var l = jdn - 1948440L + 10632L
        val n = (l - 1L) / 10631L
        l = l - 10631L * n + 354L
        val j = ((10985L - l) / 5316L) * ((50L * l) / 17719L) + (l / 5670L) * ((43L * l) / 15238L)
        l = l - ((30L - j) / 15L) * ((17719L * j) / 50L) - (j / 16L) * ((15238L * j) / 43L) + 29L
        val month = ((24L * l) / 709L).toInt().coerceIn(1, 12)
        val day = (l - (709L * month) / 24L).toInt().coerceIn(1, 30)
        val year = (30L * n + j - 30L).toInt()
        return HijriDate(year = year, month = month, day = day)
    }

    fun fromGregorian(calendar: Calendar, dayOffset: Int = 0): HijriDate {
        val clampedOffset = dayOffset.coerceIn(-1, 1)
        val gJdn = gregorianToJdn(
            year = calendar.get(Calendar.YEAR),
            month = calendar.get(Calendar.MONTH) + 1,
            day = calendar.get(Calendar.DAY_OF_MONTH)
        )
        return jdnToHijri(gJdn + clampedOffset)
    }

    fun toGregorian(hijriDate: HijriDate, dayOffset: Int = 0): GregorianDate {
        val clampedOffset = dayOffset.coerceIn(-1, 1)
        val hJdn = hijriToJdn(hijriDate.year, hijriDate.month, hijriDate.day)
        return jdnToGregorian(hJdn - clampedOffset)
    }

    fun dayOfWeekForJdn(jdn: Long): Int {
        return (((jdn + 1L) % 7L + 7L) % 7L).toInt()
    }

    fun daysInHijriMonth(year: Int, month: Int): Int {
        val start = hijriToJdn(year, month, 1)
        val (nextYear, nextMonth) = if (month == 12) (year + 1) to 1 else year to (month + 1)
        val end = hijriToJdn(nextYear, nextMonth, 1)
        return (end - start).toInt().coerceIn(29, 30)
    }

    fun shiftHijriMonth(year: Int, month: Int, deltaMonths: Int): Pair<Int, Int> {
        val zeroBased = year * 12 + (month - 1) + deltaMonths
        val newYear = Math.floorDiv(zeroBased, 12)
        val newMonth = Math.floorMod(zeroBased, 12) + 1
        return newYear to newMonth
    }

    fun eventsOn(hijriMonth: Int, hijriDay: Int): List<IslamicEvent> {
        return ISLAMIC_EVENTS.filter { it.hijriMonth == hijriMonth && it.hijriDay == hijriDay }
    }

    fun buildMonthCells(
        hijriYear: Int,
        hijriMonth: Int,
        dayOffset: Int = 0,
        todayCalendar: Calendar = Calendar.getInstance(TimeZone.getDefault())
    ): List<HijriMonthDayCell> {
        val clampedOffset = dayOffset.coerceIn(-1, 1)
        val todayJdn = gregorianToJdn(
            year = todayCalendar.get(Calendar.YEAR),
            month = todayCalendar.get(Calendar.MONTH) + 1,
            day = todayCalendar.get(Calendar.DAY_OF_MONTH)
        )
        val totalDays = daysInHijriMonth(hijriYear, hijriMonth)
        return (1..totalDays).map { day ->
            val hDate = HijriDate(hijriYear, hijriMonth, day)
            val gJdn = hijriToJdn(hijriYear, hijriMonth, day) - clampedOffset
            val gDate = jdnToGregorian(gJdn)
            HijriMonthDayCell(
                hijriDate = hDate,
                gregorianDate = gDate,
                dayOfWeek = dayOfWeekForJdn(gJdn),
                isToday = gJdn == todayJdn,
                events = eventsOn(hijriMonth, day)
            )
        }
    }

    fun eventsForHijriYear(hijriYear: Int, dayOffset: Int = 0): List<HijriEventOccurrence> {
        return ISLAMIC_EVENTS.map { event ->
            val hDate = HijriDate(hijriYear, event.hijriMonth, event.hijriDay)
            HijriEventOccurrence(
                event = event,
                hijriDate = hDate,
                gregorianDate = toGregorian(hDate, dayOffset)
            )
        }
    }

    fun monthName(hijriMonth: Int, isEnglish: Boolean): String =
        monthName(hijriMonth, if (isEnglish) LANG_EN else LANG_BN)

    fun monthName(hijriMonth: Int, lang: String): String {
        val idx = (hijriMonth - 1).coerceIn(0, 11)
        return when (normalizeLanguageCode(lang)) {
            LANG_BN -> hijriMonthsBn[idx]
            LANG_HI -> hijriMonthsHi[idx]
            else -> hijriMonthsEn[idx]
        }
    }

    fun formatHijriDate(date: HijriDate, isEnglish: Boolean): String =
        formatHijriDate(date, if (isEnglish) LANG_EN else LANG_BN)

    fun formatHijriDate(date: HijriDate, lang: String): String {
        val monthStr = monthName(date.month, lang)
        return when (normalizeLanguageCode(lang)) {
            LANG_BN -> "${BanglaUtils.toBanglaNumber(date.day)} $monthStr ${BanglaUtils.toBanglaNumber(date.year)} হিজরি"
            LANG_HI -> "${BanglaUtils.toHindiNumber(date.day)} $monthStr ${BanglaUtils.toHindiNumber(date.year)} हिजरी"
            else -> "${date.day} $monthStr ${date.year} AH"
        }
    }

    fun formatGregorianShort(date: GregorianDate, isEnglish: Boolean): String =
        formatGregorianShort(date, if (isEnglish) LANG_EN else LANG_BN)

    fun formatGregorianShort(date: GregorianDate, lang: String): String {
        val mIdx = (date.month - 1).coerceIn(0, 11)
        return when (normalizeLanguageCode(lang)) {
            LANG_BN -> "${BanglaUtils.toBanglaNumber(date.day)} ${shortGregorianMonthsBn[mIdx]}"
            LANG_HI -> "${BanglaUtils.toHindiNumber(date.day)} ${shortGregorianMonthsHi[mIdx]}"
            else -> "${date.day} ${shortGregorianMonthsEn[mIdx]}"
        }
    }

    fun formatGregorianFull(date: GregorianDate, isEnglish: Boolean): String =
        formatGregorianFull(date, if (isEnglish) LANG_EN else LANG_BN)

    fun formatGregorianFull(date: GregorianDate, lang: String): String {
        val mIdx = (date.month - 1).coerceIn(0, 11)
        return when (normalizeLanguageCode(lang)) {
            LANG_BN -> "${BanglaUtils.toBanglaNumber(date.day)} ${fullGregorianMonthsBn[mIdx]} ${BanglaUtils.toBanglaNumber(date.year)}"
            LANG_HI -> "${BanglaUtils.toHindiNumber(date.day)} ${fullGregorianMonthsHi[mIdx]} ${BanglaUtils.toHindiNumber(date.year)}"
            else -> "${date.day} ${fullGregorianMonthsEn[mIdx]} ${date.year}"
        }
    }

    fun formatGregorianMonthSpan(cells: List<HijriMonthDayCell>, isEnglish: Boolean): String =
        formatGregorianMonthSpan(cells, if (isEnglish) LANG_EN else LANG_BN)

    fun formatGregorianMonthSpan(cells: List<HijriMonthDayCell>, lang: String): String {
        if (cells.isEmpty()) return ""
        val first = cells.first().gregorianDate
        val last = cells.last().gregorianDate
        val months = when (normalizeLanguageCode(lang)) {
            LANG_BN -> shortGregorianMonthsBn
            LANG_HI -> shortGregorianMonthsHi
            else -> shortGregorianMonthsEn
        }
        val firstM = months[(first.month - 1).coerceIn(0, 11)]
        val lastM = months[(last.month - 1).coerceIn(0, 11)]
        val firstY = BanglaUtils.formatNumber(first.year, lang)
        val lastY = BanglaUtils.formatNumber(last.year, lang)
        return when {
            first.year == last.year && first.month == last.month -> "$firstM $firstY"
            first.year == last.year -> "$firstM – $lastM $firstY"
            else -> "$firstM $firstY – $lastM $lastY"
        }
    }
}
