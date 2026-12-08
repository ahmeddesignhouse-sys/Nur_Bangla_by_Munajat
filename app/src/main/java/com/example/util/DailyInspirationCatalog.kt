package com.example.util

import android.content.Context
import com.example.data.model.DuaItem
import org.json.JSONArray
import java.io.File
import java.io.InputStream
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

enum class InspirationSlot(
    val index: Int,
    val labelBn: String,
    val labelEn: String,
    val labelHi: String
) {
    SLOT_1(
        index = 0,
        labelBn = "সকাল ৫টা – ৮টা",
        labelEn = "5:00 AM – 8:00 AM",
        labelHi = "सुबह ५:०० – ८:००"
    ),
    SLOT_2(
        index = 1,
        labelBn = "সকাল ৮টা – ১১টা",
        labelEn = "8:00 AM – 11:00 AM",
        labelHi = "सुबह ८:०० – ११:००"
    ),
    SLOT_3(
        index = 2,
        labelBn = "সকাল ১১টা – পরদিন ভোর ৫টা",
        labelEn = "11:00 AM – 5:00 AM",
        labelHi = "सुबह ११:०० – अगले दिन ५:००"
    );

    fun label(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> labelBn
        LANG_HI -> labelHi
        else -> labelEn
    }

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelBn
}

enum class SpecialIslamicDay(
    val tag: String,
    val labelBn: String,
    val labelEn: String,
    val labelHi: String
) {
    EID_UL_FITR("eid_ul_fitr", "পবিত্র ঈদুল ফিতর", "Eid ul-Fitr", "पवित्र ईद-उल-फ़ित्र"),
    EID_UL_ADHA("eid_ul_adha", "পবিত্র ঈদুল আযহা", "Eid ul-Adha", "पवित्र ईद-उल-अज़हा"),
    ARAFAH("arafah", "পবিত্র আরাফার দিন", "Day of Arafah", "पवित्र अरफ़ा का दिन"),
    LAYLATUL_QADR("laylatul_qadr", "রমজানের শেষ ১০ রাত • লাইলাতুল কদর", "Last 10 Nights • Laylatul Qadr", "रमज़ान की आख़िरी १० रातें • लैलतुल क़द्र"),
    RAMADAN("ramadan", "পবিত্র রমজান", "Blessed Ramadan", "पवित्र रमज़ान"),
    SHAB_E_BARAT("shab_e_barat", "শবে বরাত (১৫ শাবান)", "Shab-e-Barat (15 Sha'ban)", "शब-ए-बरात (१५ शाबान)"),
    MUHARRAM_ASHURA("muharram_ashura", "মুহররম / পবিত্র আশুরা", "Muharram / Day of Ashura", "मुहर्रम / पवित्र आशूरा"),
    JUMMAH("jummah", "জুমার দিন", "Blessed Friday (Jummah)", "जुमा का मुबारक दिन");

    fun label(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> labelBn
        LANG_HI -> labelHi
        else -> labelEn
    }

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelBn
}

/**
 * Single-item share selector (v1.12): every shared PNG card, text post, clipboard copy,
 * or MP4 video carries EXACTLY ONE item — either the day's Hadith OR the day's Ayah, never both.
 */
enum class ShareCardItemType(
    val labelBn: String,
    val labelEn: String,
    val labelHi: String,
    val shareActionBn: String,
    val shareActionEn: String,
    val shareActionHi: String
) {
    HADITH(
        labelBn = "হাদিস",
        labelEn = "Hadith",
        labelHi = "हदीस",
        shareActionBn = "হাদিস শেয়ার",
        shareActionEn = "Share Hadith",
        shareActionHi = "हदीस शेयर करें"
    ),
    AYAH(
        labelBn = "আয়াত",
        labelEn = "Ayah",
        labelHi = "आयत",
        shareActionBn = "আয়াত শেয়ার",
        shareActionEn = "Share Ayah",
        shareActionHi = "आयत शेयर करें"
    ),
    DUA(
        labelBn = "দোয়া",
        labelEn = "Dua",
        labelHi = "दुआ",
        shareActionBn = "দোয়া শেয়ার",
        shareActionEn = "Share Dua",
        shareActionHi = "दुआ शेयर करें"
    );

    fun label(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> labelBn
        LANG_HI -> labelHi
        else -> labelEn
    }

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelBn

    fun shareActionLabel(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> shareActionBn
        LANG_HI -> shareActionHi
        else -> shareActionEn
    }

    companion object {
        val DAILY_ENTRIES: List<ShareCardItemType> = listOf(HADITH, AYAH)
    }
}

data class DailyHadithItem(
    val id: String,
    val arabic: String,
    val bangla: String,
    val english: String,
    val hindi: String = "",
    val sourceBn: String,
    val sourceEn: String,
    val sourceHi: String = "",
    val narratorBn: String,
    val narratorEn: String,
    val narratorHi: String = "",
    val specialDay: String? = null,
    val introBn: String = "",
    val introEn: String = "",
    val introHi: String = "",
    val bukhariNumber: Int? = null,
    val hasAudio: Boolean = true
) {
    val hasHindiTranslation: Boolean
        get() = hindi.isNotBlank()

    val isNoBanglaText: Boolean
        get() = HadithAudioRepository.isBukhariNoBanglaNumber(bukhariNumber) ||
            bangla.isBlank() ||
            bangla.trim() == HadithAudioRepository.BUKHARI_NO_BANGLA_TEXT

    val canPlayBookReaderAudio: Boolean
        get() = hasAudio && !isNoBanglaText

    fun isHindiFallbackToEnglish(lang: String): Boolean =
        isHindiLang(lang) && hindi.isBlank()

    fun intro(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> introBn.trim()
        LANG_HI -> introHi.trim().ifBlank { introEn.trim() }
        else -> introEn.trim()
    }

    fun meaning(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> {
            if (isNoBanglaText) {
                HadithAudioRepository.BUKHARI_NO_BANGLA_TEXT
            } else {
                bangla
            }
        }
        LANG_HI -> hindi.takeIf { it.isNotBlank() } ?: english
        else -> english
    }

    fun meaning(isEnglish: Boolean): String = if (isEnglish) english else meaning(LANG_BN)

    fun source(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> sourceBn
        LANG_HI -> sourceHi.takeIf { it.isNotBlank() } ?: sourceEn
        else -> sourceEn
    }

    fun source(isEnglish: Boolean): String = if (isEnglish) sourceEn else sourceBn

    fun narrator(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> narratorBn
        LANG_HI -> narratorHi.takeIf { it.isNotBlank() } ?: narratorEn
        else -> narratorEn
    }

    fun narrator(isEnglish: Boolean): String = if (isEnglish) narratorEn else narratorBn
}

data class DailyAyahItem(
    val id: String,
    val arabic: String,
    val bangla: String,
    val english: String,
    val hindi: String = "",
    val sourceBn: String,
    val sourceEn: String,
    val sourceHi: String = "",
    val specialDay: String? = null
) {
    val hasHindiTranslation: Boolean
        get() = hindi.isNotBlank()

    fun isHindiFallbackToEnglish(lang: String): Boolean =
        isHindiLang(lang) && hindi.isBlank()

    fun meaning(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> bangla
        LANG_HI -> hindi.takeIf { it.isNotBlank() } ?: english
        else -> english
    }

    fun meaning(isEnglish: Boolean): String = if (isEnglish) english else bangla

    fun source(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> sourceBn
        LANG_HI -> sourceHi.takeIf { it.isNotBlank() } ?: sourceEn
        else -> sourceEn
    }

    fun source(isEnglish: Boolean): String = if (isEnglish) sourceEn else sourceBn
}

/**
 * Contiguous single-surah Quran passage built at share time from `ayahs_catalog.json` (v1.13).
 * Starts with the day's ayat and appends consecutive following ayats from the SAME surah in exact
 * order until the meaning/instruction is complete — NEVER skipping ayats, NEVER jumping surahs,
 * and NEVER inventing ayats not present in `ayahs_catalog.json`.
 */
data class DailyAyahPassage(
    val ayahs: List<DailyAyahItem>,
    val surahNumber: Int,
    val startAyahNumber: Int,
    val endAyahNumber: Int,
    val surahNameBn: String,
    val surahNameEn: String,
    val surahNameHi: String,
    val requestedCount: Int? = null
) {
    val isMultiAyah: Boolean
        get() = ayahs.size > 1

    val isShortenedFromRequest: Boolean
        get() = requestedCount != null && ayahs.size < requestedCount

    /**
     * Honest note shown on the card & preview ONLY when the user requested 3 or 5 ayats
     * and the surah ended before that count could be reached.
     */
    fun shortenedNotice(lang: String): String? {
        val req = requestedCount ?: return null
        if (ayahs.size >= req) return null
        val extraFollowing = (ayahs.size - 1).coerceAtLeast(0)
        val normLang = normalizeLanguageCode(lang)
        return if (extraFollowing == 0) {
            when (normLang) {
                LANG_BN -> "এটি এই সূরার শেষ আয়াত"
                LANG_HI -> "यह इस सूरह की अंतिम आयत है"
                else -> "This is the last ayat of this surah"
            }
        } else {
            when (normLang) {
                LANG_BN -> "এই অংশে আর ${BanglaUtils.toBanglaNumber(extraFollowing)}টি আয়াত আছে"
                LANG_HI -> "इस भाग में केवल ${BanglaUtils.toHindiNumber(extraFollowing)} और आयत है"
                else -> "Only $extraFollowing more ayat${if (extraFollowing == 1) "" else "s"} remain${if (extraFollowing == 1) "s" else ""} in this surah"
            }
        }
    }

    /**
     * Concise localized ayah count indicator shown on the Ayah share card and preview so the user
     * always sees how many ayats are shown out of the selected count (v1.18 Follow-up 2).
     * Examples:
     * - BN: "১টি আয়াত দেখাচ্ছে", "৩টি আয়াত দেখাচ্ছে", "৩টির মধ্যে ২টি আয়াত দেখাচ্ছে"
     * - EN: "Showing 1 ayat", "Showing 3 of 3 ayats", "Showing 2 of 3 ayats", "Showing 4 ayats"
     * - HI: "१ आयत दिखा रहा है", "३ में से २ आयत दिखा रहा है"
     */
    fun ayahCountIndicator(lang: String): String {
        val shown = ayahs.size.coerceAtLeast(1)
        val req = requestedCount
        val normLang = normalizeLanguageCode(lang)
        return when {
            req != null && shown < req -> when (normLang) {
                LANG_BN -> "${BanglaUtils.toBanglaNumber(req)}টির মধ্যে ${BanglaUtils.toBanglaNumber(shown)}টি আয়াত দেখাচ্ছে"
                LANG_HI -> "${BanglaUtils.toHindiNumber(req)} में से ${BanglaUtils.toHindiNumber(shown)} आयत दिखा रहा है"
                else -> "Showing $shown of $req ayats"
            }
            req != null && req > 1 -> when (normLang) {
                LANG_BN -> "${BanglaUtils.toBanglaNumber(shown)}টি আয়াত দেখাচ্ছে"
                LANG_HI -> "${BanglaUtils.toHindiNumber(shown)} आयतें दिखा रहा है"
                else -> "Showing $shown of $req ayats"
            }
            shown == 1 -> when (normLang) {
                LANG_BN -> "১টি আয়াত দেখাচ্ছে"
                LANG_HI -> "१ आयत दिखा रहा है"
                else -> "Showing 1 ayat"
            }
            else -> when (normLang) {
                LANG_BN -> "${BanglaUtils.toBanglaNumber(shown)}টি আয়াত দেখাচ্ছে"
                LANG_HI -> "${BanglaUtils.toHindiNumber(shown)} आयतें दिखा रहा है"
                else -> "Showing $shown ayats"
            }
        }
    }

    /** Exact ordered list of ayah numbers in this contiguous passage (e.g. [255, 256, 257]). */
    val ayahNumbers: List<Int>
        get() = if (surahNumber > 0 && startAyahNumber > 0 && endAyahNumber >= startAyahNumber) {
            (startAyahNumber..endAyahNumber).toList()
        } else {
            emptyList()
        }

    val hasCompleteHindiTranslation: Boolean
        get() = ayahs.all { it.hasHindiTranslation }

    fun isHindiFallbackToEnglish(lang: String): Boolean =
        isHindiLang(lang) && !hasCompleteHindiTranslation

    fun formattedSource(lang: String): String {
        val normLang = normalizeLanguageCode(lang)
        if (surahNumber <= 0 || startAyahNumber <= 0) {
            return ayahs.first().source(normLang)
        }
        return if (startAyahNumber == endAyahNumber) {
            when (normLang) {
                LANG_BN -> "$surahNameBn, আয়াত ${BanglaUtils.toBanglaNumber(startAyahNumber)}"
                LANG_HI -> "$surahNameHi, आयत ${BanglaUtils.toHindiNumber(startAyahNumber)}"
                else -> "$surahNameEn, Ayah $startAyahNumber"
            }
        } else {
            when (normLang) {
                LANG_BN -> "$surahNameBn, আয়াত ${BanglaUtils.toBanglaNumber(startAyahNumber)}–${BanglaUtils.toBanglaNumber(endAyahNumber)}"
                LANG_HI -> "$surahNameHi, आयत ${BanglaUtils.toHindiNumber(startAyahNumber)}–${BanglaUtils.toHindiNumber(endAyahNumber)}"
                else -> "$surahNameEn, Ayahs $startAyahNumber–$endAyahNumber"
            }
        }
    }

    /**
     * Compact title reference formatted for Line 1 of social captions:
     * - BN: "সূরা আল-হিজর ১০-১১" (or "সূরা আল-হিজর ১০")
     * - EN: "Surah Al-Hijr 10-11" (or "Surah Al-Hijr 10")
     * - HI: "सूरह अल-हिज्र १०-११" (or "सूरह अल-हिज्र १०")
     */
    fun formattedTitleRange(lang: String): String {
        val normLang = normalizeLanguageCode(lang)
        if (surahNumber <= 0 || startAyahNumber <= 0) return formattedSource(normLang)
        val rawName = when (normLang) {
            LANG_BN -> surahNameBn.trim()
            LANG_HI -> surahNameHi.trim()
            else -> surahNameEn.trim()
        }
        val prefixedName = when (normLang) {
            LANG_BN -> if (rawName.startsWith("সূরা")) rawName else "সূরা $rawName"
            LANG_HI -> if (rawName.startsWith("सूरह")) rawName else "सूरह $rawName"
            else -> if (rawName.startsWith("Surah", ignoreCase = true)) rawName else "Surah $rawName"
        }
        val rangeStr = if (startAyahNumber == endAyahNumber) {
            BanglaUtils.formatNumber(startAyahNumber, normLang)
        } else {
            "${BanglaUtils.formatNumber(startAyahNumber, normLang)}-${BanglaUtils.formatNumber(endAyahNumber, normLang)}"
        }
        return "$prefixedName $rangeStr"
    }

    /** Full Arabic of every ayat in the passage with traditional mushaf verse markers ﴿١﴾. */
    fun combinedArabic(): String {
        if (ayahs.size == 1) return ayahs.first().arabic.trim()
        return ayahs.mapIndexed { idx, item ->
            val num = if (startAyahNumber > 0) startAyahNumber + idx else idx + 1
            "${item.arabic.trim()} ﴿${toArabicIndicNumber(num)}﴾"
        }.joinToString(" ")
    }

    /** Full translation of every ayat in the passage in the active language (zero truncation). */
    fun combinedMeaning(lang: String): String {
        if (ayahs.size == 1) return ayahs.first().meaning(lang).trim()
        val normLang = normalizeLanguageCode(lang)
        return ayahs.mapIndexed { idx, item ->
            val num = if (startAyahNumber > 0) startAyahNumber + idx else idx + 1
            val numLabel = BanglaUtils.formatNumber(num, normLang)
            "($numLabel) ${item.meaning(normLang).trim()}"
        }.joinToString("\n")
    }

    companion object {
        private val ARABIC_INDIC_DIGITS = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

        fun toArabicIndicNumber(number: Int): String {
            return number.toString().map { ch ->
                if (ch in '0'..'9') ARABIC_INDIC_DIGITS[ch - '0'] else ch
            }.joinToString("")
        }
    }
}

/**
 * User-selectable Ayah passage length for Daily Ayah sharing (card, preview, text, and video).
 * Default is [FULL] to preserve v1.13–v1.15 full-passage behavior unless the user chooses 1, 3, or 5.
 */
enum class AyahPassageLength(
    val id: String,
    val maxCount: Int?,
    val labelBn: String,
    val labelEn: String,
    val labelHi: String
) {
    ONE(
        id = "1",
        maxCount = 1,
        labelBn = "১",
        labelEn = "1",
        labelHi = "१"
    ),
    THREE(
        id = "3",
        maxCount = 3,
        labelBn = "৩",
        labelEn = "3",
        labelHi = "३"
    ),
    FIVE(
        id = "5",
        maxCount = 5,
        labelBn = "৫",
        labelEn = "5",
        labelHi = "५"
    ),
    FULL(
        id = "full",
        maxCount = null,
        labelBn = "পূর্ণ অংশ",
        labelEn = "Full passage",
        labelHi = "पूरा अंश"
    );

    fun label(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> labelBn
        LANG_HI -> labelHi
        else -> labelEn
    }

    companion object {
        val DEFAULT: AyahPassageLength = FULL

        fun fromId(id: String?): AyahPassageLength {
            if (id.isNullOrBlank()) return DEFAULT
            return entries.firstOrNull {
                it.id.equals(id.trim(), ignoreCase = true) ||
                    it.name.equals(id.trim(), ignoreCase = true)
            } ?: DEFAULT
        }
    }
}

/**
 * The 7 authentic Hadith books present in `hadiths_catalog.json` (total 1,095 hadiths).
 */
enum class HadithBook(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val titleHi: String,
    val sourcePrefixEn: String,
    // One-line toggle per book: set true when that book's Bangla narration audio is released.
    val bookReaderAudioEnabled: Boolean = false
) {
    BUKHARI(
        id = "bukhari",
        titleEn = "Sahih al-Bukhari",
        titleBn = "সহিহ বুখারী",
        titleHi = "सहीह अल-बुख़ारी",
        sourcePrefixEn = "Sahih al-Bukhari",
        bookReaderAudioEnabled = true
    ),
    MUSLIM(
        id = "muslim",
        titleEn = "Sahih Muslim",
        titleBn = "সহিহ মুসলিম",
        titleHi = "सहीह मुस्लिम",
        sourcePrefixEn = "Sahih Muslim"
    ),
    IBN_MAJAH(
        id = "ibn_majah",
        titleEn = "Sunan Ibn Majah",
        titleBn = "সুনান ইবনে মাজাহ",
        titleHi = "सुनन इब्न माजा",
        sourcePrefixEn = "Sunan Ibn Majah"
    ),
    TIRMIDHI(
        id = "tirmidhi",
        titleEn = "Jami at-Tirmidhi",
        titleBn = "জামে তিরমিযী",
        titleHi = "जामे अत-तिर्मिज़ी",
        sourcePrefixEn = "Jami at-Tirmidhi"
    ),
    ABU_DAWUD(
        id = "abu_dawud",
        titleEn = "Sunan Abu Dawud",
        titleBn = "সুনান আবু দাউদ",
        titleHi = "सुनन अबू दाऊद",
        sourcePrefixEn = "Sunan Abu Dawud"
    ),
    NASAI(
        id = "nasai",
        titleEn = "Sunan an-Nasa'i",
        titleBn = "সুনান নাসাঈ",
        titleHi = "सुनन अन-नसाई",
        sourcePrefixEn = "Sunan an-Nasa'i"
    ),
    MUWATTA(
        id = "muwatta",
        titleEn = "Muwatta Malik",
        titleBn = "মুয়াত্তা মালিক",
        titleHi = "मुवत्ता मालिक",
        sourcePrefixEn = "Muwatta Malik"
    );

    fun title(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> titleBn
        LANG_HI -> titleHi
        else -> titleEn
    }

    companion object {
        fun fromSourceEn(sourceEn: String): HadithBook {
            val trimmed = sourceEn.trim()
            return entries.firstOrNull { trimmed.startsWith(it.sourcePrefixEn, ignoreCase = true) }
                ?: BUKHARI
        }
    }
}

data class DailyInspirationEntry(
    val dateKey: String,
    val daysAgo: Int,
    val gregorianDateBn: String,
    val gregorianDateEn: String,
    val gregorianDateHi: String = gregorianDateEn,
    val hijriDateBn: String,
    val hijriDateEn: String,
    val hijriDateHi: String = hijriDateEn,
    val hadith: DailyHadithItem,
    val ayah: DailyAyahItem,
    val slot: InspirationSlot = InspirationSlot.SLOT_1,
    val specialDay: SpecialIslamicDay? = null
) {
    fun gregorianDate(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> gregorianDateBn
        LANG_HI -> gregorianDateHi
        else -> gregorianDateEn
    }

    fun gregorianDate(isEnglish: Boolean): String = if (isEnglish) gregorianDateEn else gregorianDateBn

    fun hijriDate(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> hijriDateBn
        LANG_HI -> hijriDateHi
        else -> hijriDateEn
    }

    fun hijriDate(isEnglish: Boolean): String = if (isEnglish) hijriDateEn else hijriDateBn

    fun slotLabel(lang: String): String = slot.label(lang)
    fun slotLabel(isEnglish: Boolean): String = slot.label(isEnglish)

    fun specialDayLabel(lang: String): String? = specialDay?.label(lang)
    fun specialDayLabel(isEnglish: Boolean): String? = specialDay?.label(isEnglish)

    /**
     * Single-item share caption (v1.16):
     * - Line 1 (Title): App name FIRST + reference + Hijri date ONLY (never Gregorian date in Title).
     * - Item text: Single item ONLY (Ayah passage matching [ayahPassageLength] / [ayahPassageOverride] OR Hadith, never both).
     * - Hashtags: Required Bangla + English + topic hashtags.
     * - Reciter credit line (for Ayah when supplied).
     * - Last line: Nur Bangla download link footer ([AppLinks.APP_DOWNLOAD_URL]).
     */
    fun formatShareTitle(
        itemType: ShareCardItemType,
        lang: String,
        ayahPassageOverride: DailyAyahPassage? = null,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        duaItem: DuaItem? = null
    ): String {
        val normLang = normalizeLanguageCode(lang)
        return when (itemType) {
            ShareCardItemType.AYAH -> {
                val passage = ayahPassageOverride ?: DailyInspirationCatalog.buildAyahPassage(ayah, ayahPassageLength)
                val rangeTitle = passage.formattedTitleRange(normLang)
                when (normLang) {
                    LANG_BN -> "নূর বাংলা আজকের আয়াত — কুরআন • $rangeTitle • $hijriDateBn"
                    LANG_HI -> "नूर बांग्ला आज की आयत — क़ुरआन • $rangeTitle • $hijriDateHi"
                    else -> "Nur Bangla Today's Ayah — Quran • $rangeTitle • $hijriDateEn"
                }
            }
            ShareCardItemType.HADITH -> {
                when (normLang) {
                    LANG_BN -> "নূর বাংলা আজকের হাদিস — ${hadith.sourceBn} • $hijriDateBn"
                    LANG_HI -> "नूर बांग्ला आज की हदीस — ${hadith.source(LANG_HI)} • $hijriDateHi"
                    else -> "Nur Bangla Today's Hadith — ${hadith.sourceEn} • $hijriDateEn"
                }
            }
            ShareCardItemType.DUA -> {
                val duaTitle = duaItem?.title(normLang)?.takeIf { it.isNotBlank() }
                    ?: tr(normLang, "মাসনুন দোয়া", "Authentic Dua", "मसनून दुआ")
                when (normLang) {
                    LANG_BN -> "নূর বাংলা দোয়া — $duaTitle • $hijriDateBn"
                    LANG_HI -> "नूर बांग्ला दुआ — $duaTitle • $hijriDateHi"
                    else -> "Nur Bangla Dua — $duaTitle • $hijriDateEn"
                }
            }
        }
    }

    /**
     * Builds single-item Dua body text strictly following the v1.20 order:
     * benefit (ফজিলত) -> translation (অনুবাদ) -> transliteration (উচ্চারণ) -> Arabic (আরবি) -> when/how -> reference.
     */
    private fun formatDuaBodyBlock(dua: DuaItem, normLang: String): String = buildString {
        val benefitText = dua.benefit(normLang)
        if (benefitText.isNotBlank()) {
            appendLine("${tr(normLang, "ফজিলত", "Benefit", "फ़ज़ीलत")}: $benefitText")
            appendLine()
        }
        appendLine("${tr(normLang, "অনুবাদ", "Translation", "अनुवाद")}: ${dua.meaning(normLang)}")
        val translit = dua.transliteration(normLang)
        if (translit.isNotBlank()) {
            appendLine()
            appendLine("${tr(normLang, "উচ্চারণ", "Transliteration", "उच्चारण")}: $translit")
        }
        if (dua.arabic.isNotBlank()) {
            appendLine()
            appendLine(dua.arabic)
        }
        val whenText = dua.whenToRead(normLang)
        val howText = dua.howToDo(normLang)
        if (whenText.isNotBlank() || howText.isNotBlank()) {
            appendLine()
            if (whenText.isNotBlank()) {
                appendLine("${tr(normLang, "কখন পড়বেন", "When", "कब पढ़ें")}: $whenText")
            }
            if (howText.isNotBlank()) {
                appendLine("${tr(normLang, "কীভাবে আমল করবেন", "How", "कैसे अमल करें")}: $howText")
            }
        }
        val ref = dua.reference(normLang)
        if (ref.isNotBlank()) {
            appendLine()
            append("— $ref")
        }
    }.trim()

    fun formatShareText(
        itemType: ShareCardItemType,
        lang: String,
        reciterCreditLine: String? = null,
        ayahPassageOverride: DailyAyahPassage? = null,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        duaItem: DuaItem? = null
    ): String {
        val normLang = normalizeLanguageCode(lang)
        if (itemType == ShareCardItemType.DUA && duaItem != null) {
            return buildString {
                appendLine(formatShareTitle(ShareCardItemType.DUA, normLang, duaItem = duaItem))
                appendLine()
                appendLine(formatDuaBodyBlock(duaItem, normLang))
                appendLine()
                appendLine(duaShareHashtags(duaItem))
                appendLine()
                append(AppLinks.shareCaptionFooter(normLang))
            }.trim()
        }
        return when (normLang) {
            LANG_HI -> buildString {
                val resolvedPassage = if (itemType == ShareCardItemType.AYAH) {
                    ayahPassageOverride ?: DailyInspirationCatalog.buildAyahPassage(ayah, ayahPassageLength)
                } else {
                    null
                }
                appendLine(formatShareTitle(itemType, LANG_HI, resolvedPassage, ayahPassageLength, duaItem))
                specialDay?.let { appendLine("विशेष दिन: ${it.labelHi}") }
                appendLine()
                when (itemType) {
                    ShareCardItemType.HADITH -> {
                        appendLine("हदीस (${hadith.source(LANG_HI)}):")
                        if (hadith.hasHindiTranslation) {
                            appendLine("हिन्दी: ${hadith.hindi}")
                        } else {
                            appendLine(DailyInspirationCatalog.HINDI_FALLBACK_NOTE)
                        }
                        appendLine("English: ${hadith.english}")
                        appendLine(hadith.arabic)
                        appendLine()
                        appendLine(HADITH_SHARE_HASHTAGS)
                    }
                    ShareCardItemType.AYAH -> {
                        val passage = resolvedPassage!!
                        appendLine("${passage.formattedSource(LANG_HI)}:")
                        if (passage.hasCompleteHindiTranslation) {
                            appendLine("हिन्दी: ${passage.combinedMeaning(LANG_HI)}")
                        } else {
                            appendLine(DailyInspirationCatalog.HINDI_FALLBACK_NOTE)
                        }
                        appendLine("English: ${passage.combinedMeaning(LANG_EN)}")
                        appendLine(passage.combinedArabic())
                        appendLine()
                        appendLine(AYAH_SHARE_HASHTAGS)
                        if (!reciterCreditLine.isNullOrBlank()) {
                            appendLine(reciterCreditLine)
                        }
                    }
                    ShareCardItemType.DUA -> {
                        appendLine(DUA_SHARE_HASHTAGS)
                    }
                }
                appendLine()
                append(AppLinks.shareCaptionFooter(LANG_HI))
            }.trim()

            LANG_BN -> formatShareText(
                itemType = itemType,
                isEnglish = false,
                reciterCreditLine = reciterCreditLine,
                ayahPassageOverride = ayahPassageOverride,
                ayahPassageLength = ayahPassageLength,
                duaItem = duaItem
            )
            else -> formatShareText(
                itemType = itemType,
                isEnglish = true,
                reciterCreditLine = reciterCreditLine,
                ayahPassageOverride = ayahPassageOverride,
                ayahPassageLength = ayahPassageLength,
                duaItem = duaItem
            )
        }
    }

    fun formatShareText(
        itemType: ShareCardItemType,
        isEnglish: Boolean,
        reciterCreditLine: String? = null,
        ayahPassageOverride: DailyAyahPassage? = null,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        duaItem: DuaItem? = null
    ): String {
        val targetLang = if (isEnglish) LANG_EN else LANG_BN
        if (itemType == ShareCardItemType.DUA && duaItem != null) {
            return buildString {
                appendLine(formatShareTitle(ShareCardItemType.DUA, targetLang, duaItem = duaItem))
                appendLine()
                appendLine(formatDuaBodyBlock(duaItem, targetLang))
                appendLine()
                appendLine(duaShareHashtags(duaItem))
                appendLine()
                append(AppLinks.shareCaptionFooter(isEnglish = isEnglish))
            }.trim()
        }
        return buildString {
            val resolvedPassage = if (itemType == ShareCardItemType.AYAH) {
                ayahPassageOverride ?: DailyInspirationCatalog.buildAyahPassage(ayah, ayahPassageLength)
            } else {
                null
            }
            appendLine(formatShareTitle(itemType, targetLang, resolvedPassage, ayahPassageLength, duaItem))
            if (isEnglish) {
                specialDay?.let { appendLine("Special Day: ${it.labelEn}") }
                appendLine()
                when (itemType) {
                    ShareCardItemType.HADITH -> {
                        appendLine("Hadith (${hadith.sourceEn}):")
                        appendLine("English: ${hadith.english}")
                        appendLine("Bangla: ${hadith.bangla}")
                        appendLine(hadith.arabic)
                        appendLine()
                        appendLine(HADITH_SHARE_HASHTAGS)
                    }
                    ShareCardItemType.AYAH -> {
                        val passage = resolvedPassage!!
                        appendLine("${passage.formattedSource(LANG_EN)}:")
                        appendLine("English: ${passage.combinedMeaning(LANG_EN)}")
                        appendLine("Bangla: ${passage.combinedMeaning(LANG_BN)}")
                        appendLine(passage.combinedArabic())
                        appendLine()
                        appendLine(AYAH_SHARE_HASHTAGS)
                        if (!reciterCreditLine.isNullOrBlank()) {
                            appendLine(reciterCreditLine)
                        }
                    }
                    ShareCardItemType.DUA -> {
                        appendLine(DUA_SHARE_HASHTAGS)
                    }
                }
                appendLine()
                append(AppLinks.shareCaptionFooter(isEnglish = true))
            } else {
                specialDay?.let { appendLine("বিশেষ দিন: ${it.labelBn}") }
                appendLine()
                when (itemType) {
                    ShareCardItemType.HADITH -> {
                        appendLine("হাদিস (${hadith.sourceBn}):")
                        appendLine("বাংলা: ${hadith.bangla}")
                        appendLine("English: ${hadith.english}")
                        appendLine(hadith.arabic)
                        appendLine()
                        appendLine(HADITH_SHARE_HASHTAGS)
                    }
                    ShareCardItemType.AYAH -> {
                        val passage = resolvedPassage!!
                        appendLine("${passage.formattedSource(LANG_BN)}:")
                        appendLine("বাংলা: ${passage.combinedMeaning(LANG_BN)}")
                        appendLine("English: ${passage.combinedMeaning(LANG_EN)}")
                        appendLine(passage.combinedArabic())
                        appendLine()
                        appendLine(AYAH_SHARE_HASHTAGS)
                        if (!reciterCreditLine.isNullOrBlank()) {
                            appendLine(reciterCreditLine)
                        }
                    }
                    ShareCardItemType.DUA -> {
                        appendLine(DUA_SHARE_HASHTAGS)
                    }
                }
                appendLine()
                append(AppLinks.shareCaptionFooter(isEnglish = false))
            }
        }.trim()
    }

    /**
     * Platform-specific ready-to-post caption (v1.18 + v1.20):
     * - Single-item rule (1 Ayah OR 1 Hadith OR 1 Dua, never two together)
     * - Title rule (App name first + reference/title + Hijri date ONLY, never Gregorian)
     * - Every share carries hashtags (including Dua: #নূরবাংলা #NurBangla #দোয়া #Dua #IslamicReminder + category tag)
     * - X strictly capped at <= 280 characters while keeping hashtags
     */
    fun formatPlatformShareText(
        platform: ShareCaptionFormat,
        itemType: ShareCardItemType,
        lang: String,
        reciterCreditLine: String? = null,
        ayahPassageOverride: DailyAyahPassage? = null,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        duaItem: DuaItem? = null
    ): String {
        val normLang = normalizeLanguageCode(lang)
        val passage = if (itemType == ShareCardItemType.AYAH) {
            ayahPassageOverride ?: DailyInspirationCatalog.buildAyahPassage(ayah, ayahPassageLength)
        } else {
            null
        }
        val title = formatShareTitle(itemType, normLang, passage, ayahPassageLength, duaItem)
        val mainTranslation = when (itemType) {
            ShareCardItemType.AYAH -> passage!!.combinedMeaning(normLang)
            ShareCardItemType.HADITH -> hadith.meaning(normLang)
            ShareCardItemType.DUA -> if (duaItem != null) {
                formatDuaBodyBlock(duaItem, normLang)
            } else {
                ""
            }
        }
        val shortSummaryForReel = when (itemType) {
            ShareCardItemType.DUA -> duaItem?.let { d ->
                val b = d.benefit(normLang)
                val m = d.meaning(normLang)
                if (b.isNotBlank()) "$b — $m" else m
            } ?: ""
            else -> mainTranslation
        }
        val sourceLine = when (itemType) {
            ShareCardItemType.AYAH -> "— ${passage!!.formattedSource(normLang)}"
            ShareCardItemType.HADITH -> "— ${hadith.source(normLang)}"
            ShareCardItemType.DUA -> ""
        }
        val arabicBlock = if (itemType == ShareCardItemType.AYAH) passage!!.combinedArabic() else ""
        val reciterLine = if (itemType == ShareCardItemType.AYAH && !reciterCreditLine.isNullOrBlank()) {
            reciterCreditLine
        } else {
            null
        }
        val baseTags = when (itemType) {
            ShareCardItemType.AYAH -> AYAH_SHARE_HASHTAGS
            ShareCardItemType.HADITH -> HADITH_SHARE_HASHTAGS
            ShareCardItemType.DUA -> duaShareHashtags(duaItem)
        }
        val footer = AppLinks.shareCaptionFooter(normLang)

        return when (platform) {
            ShareCaptionFormat.FACEBOOK_POST -> buildString {
                appendLine(title)
                if (itemType != ShareCardItemType.DUA) {
                    specialDay?.let { appendLine(it.label(normLang)) }
                }
                appendLine()
                appendLine(mainTranslation)
                if (arabicBlock.isNotBlank()) {
                    appendLine()
                    appendLine(arabicBlock)
                }
                if (sourceLine.isNotBlank()) {
                    appendLine(sourceLine)
                }
                reciterLine?.let {
                    appendLine()
                    appendLine(it)
                }
                appendLine()
                appendLine("$baseTags #DailyIslam #IslamicPost")
                appendLine()
                append(footer)
            }.trim()

            ShareCaptionFormat.FACEBOOK_REEL -> buildString {
                appendLine(title)
                appendLine()
                val shortQuote = shortSummaryForReel.replace("\n", " ").trim().let {
                    if (it.length > 220) it.take(217).trimEnd() + "…" else it
                }
                appendLine(shortQuote)
                if (sourceLine.isNotBlank()) {
                    appendLine(sourceLine)
                } else if (itemType == ShareCardItemType.DUA && duaItem != null && duaItem.reference(normLang).isNotBlank()) {
                    appendLine("— ${duaItem.reference(normLang)}")
                }
                reciterLine?.let { appendLine(it) }
                appendLine()
                appendLine("$baseTags #Reels #IslamicReels #Shorts")
                appendLine()
                append(footer)
            }.trim()

            ShareCaptionFormat.YOUTUBE -> buildString {
                val titlePrefix = tr(normLang, "শিরোনাম", "Title", "शीर्षक")
                val descPrefix = tr(normLang, "বিবরণ", "Description", "विवरण")
                appendLine("$titlePrefix: $title")
                appendLine()
                appendLine("$descPrefix:")
                appendLine(mainTranslation)
                if (arabicBlock.isNotBlank()) {
                    appendLine()
                    appendLine(arabicBlock)
                }
                if (sourceLine.isNotBlank()) {
                    appendLine(sourceLine)
                }
                reciterLine?.let {
                    appendLine()
                    appendLine(it)
                }
                appendLine()
                appendLine("$baseTags #Shorts #YouTubeShorts #IslamicVideo")
                appendLine()
                append(footer)
            }.trim()

            ShareCaptionFormat.INSTAGRAM -> buildString {
                appendLine(title)
                appendLine("•")
                appendLine(mainTranslation)
                if (arabicBlock.isNotBlank()) {
                    appendLine()
                    appendLine(arabicBlock)
                }
                if (sourceLine.isNotBlank()) {
                    appendLine(sourceLine)
                }
                reciterLine?.let { appendLine(it) }
                appendLine("•")
                appendLine("$baseTags #InstagramIslam #DailyReminder #Deen")
                appendLine()
                append(footer)
            }.trim()

            ShareCaptionFormat.X -> {
                val xTags = when (itemType) {
                    ShareCardItemType.AYAH -> "#NurBangla #Quran #IslamicReminder"
                    ShareCardItemType.HADITH -> "#NurBangla #Hadith #IslamicReminder"
                    ShareCardItemType.DUA -> DUA_SHARE_HASHTAGS
                }
                val link = AppLinks.APP_DOWNLOAD_URL
                val fixedTail = "\n$xTags\n$link"
                val maxPrefixLen = (280 - fixedTail.length).coerceAtLeast(24)
                val cleanTitle = title.trim()
                val cleanQuote = shortSummaryForReel.replace("\n", " ").trim()
                val combinedHead = "$cleanTitle\n$cleanQuote"
                val fittedHead = if (combinedHead.length <= maxPrefixLen) {
                    combinedHead
                } else if (cleanTitle.length + 12 < maxPrefixLen) {
                    val quoteBudget = maxPrefixLen - cleanTitle.length - 2
                    "$cleanTitle\n${cleanQuote.take((quoteBudget - 1).coerceAtLeast(1)).trimEnd()}…"
                } else {
                    cleanTitle.take((maxPrefixLen - 1).coerceAtLeast(1)).trimEnd() + "…"
                }
                (fittedHead + fixedTail).take(280)
            }

            ShareCaptionFormat.WHATSAPP,
            ShareCaptionFormat.TELEGRAM,
            ShareCaptionFormat.MESSENGER -> buildString {
                appendLine("*$title*")
                appendLine()
                appendLine(mainTranslation)
                if (arabicBlock.isNotBlank()) {
                    appendLine()
                    appendLine(arabicBlock)
                }
                if (sourceLine.isNotBlank()) {
                    appendLine(sourceLine)
                }
                reciterLine?.let {
                    appendLine()
                    appendLine(it)
                }
                appendLine()
                appendLine(baseTags)
                appendLine()
                append(footer)
            }.trim()
        }
    }

    fun formatShareText(lang: String): String = formatShareText(ShareCardItemType.HADITH, lang)

    fun formatShareText(isEnglish: Boolean): String = formatShareText(ShareCardItemType.HADITH, isEnglish)

    companion object {
        const val AYAH_SHARE_HASHTAGS: String =
            "#নূরবাংলা #NurBangla #আজকেরআয়াত #Quran #IslamicReminder"
        const val HADITH_SHARE_HASHTAGS: String =
            "#নূরবাংলা #NurBangla #আজকেরহাদিস #Hadith #IslamicReminder"
        const val DUA_SHARE_HASHTAGS: String =
            "#নূরবাংলা #NurBangla #দোয়া #Dua #IslamicReminder"

        fun duaShareHashtags(dua: DuaItem?): String {
            val catTag = dua?.category?.shareHashtag?.takeIf { it.isNotBlank() }
            return if (catTag != null) "$DUA_SHARE_HASHTAGS $catTag" else DUA_SHARE_HASHTAGS
        }
    }
}

/**
 * Platform-ready share caption formats (v1.18 Feature 8).
 */
enum class ShareCaptionFormat(
    val id: String,
    val labelBn: String,
    val labelEn: String,
    val labelHi: String
) {
    FACEBOOK_POST("fb_post", "Facebook পোস্ট", "Facebook Post", "Facebook पोस्ट"),
    FACEBOOK_REEL("fb_reel", "Facebook রিল", "Facebook Reel", "Facebook रील"),
    YOUTUBE("youtube", "YouTube", "YouTube", "YouTube"),
    INSTAGRAM("instagram", "Instagram", "Instagram", "Instagram"),
    X("x", "X", "X", "X"),
    WHATSAPP("whatsapp", "WhatsApp", "WhatsApp", "WhatsApp"),
    TELEGRAM("telegram", "Telegram", "Telegram", "Telegram"),
    MESSENGER("messenger", "Messenger", "Messenger", "Messenger");

    fun label(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> labelBn
        LANG_HI -> labelHi
        else -> labelEn
    }
}

/**
 * Verified 1,095-Hadith & 1,095-Ayah catalog loaded once from bundled asset JSON files
 * (`hadiths_catalog.json`, `ayahs_catalog.json`) and cached in memory.
 *
 * 3-slot daily rotation in Asia/Dhaka time (zero repeats across 365 days = 1,095 slots):
 * - Slot 1 (index 0): 05:00 – 08:00
 * - Slot 2 (index 1): 08:00 – 11:00
 * - Slot 3 (index 2): 11:00 – 05:00 next day
 *
 * Mapping: index = (dayOfYear - 1) * 3 + slot, where dayOfYear is 1..365 and slot is 0, 1, 2.
 * Leap-year note: For day 366 of a leap year, indices 0..2 are reused for that single extra day.
 */
object DailyInspirationCatalog {

    const val HADITHS_ASSET_FILE = "hadiths_catalog.json"
    const val AYAHS_ASSET_FILE = "ayahs_catalog.json"
    const val QURAN_PASSAGE_EXPANSION_ASSET_FILE = "quran_passage_expansion.json"
    const val HINDI_FALLBACK_NOTE = "हिंदी अनुवाद जल्द आ रहा है / Hindi translation coming soon"
    val DHAKA_TIMEZONE: TimeZone = TimeZone.getTimeZone("Asia/Dhaka")

    @Volatile
    private var cachedHadiths: List<DailyHadithItem>? = null

    @Volatile
    private var cachedAyahs: List<DailyAyahItem>? = null

    @Volatile
    private var specialHadithByTag: Map<String, DailyHadithItem> = emptyMap()

    @Volatile
    private var specialAyahByTag: Map<String, DailyAyahItem> = emptyMap()

    @Volatile
    private var ayahsBySurahAndNumber: Map<Int, Map<Int, DailyAyahItem>> = emptyMap()

    private val SURAH_AYAH_REGEX = Regex("""(\d+)\s*:\s*(\d+)""")
    private val TRAILING_REF_REGEX = Regex("""[\s\u00A0]*[0-9০-৯०-९]+\s*:\s*[0-9০-৯०-९]+\s*$""")
    private const val MAX_PASSAGE_AYAHS = 5
    private const val TARGET_MIN_ENGLISH_CHARS = 220
    private const val MAX_PASSAGE_ENGLISH_CHARS = 650

    data class ParsedAyahRef(
        val surahNumber: Int,
        val ayahNumber: Int,
        val surahNameBn: String,
        val surahNameEn: String,
        val surahNameHi: String
    )

    fun parseAyahReference(item: DailyAyahItem): ParsedAyahRef? {
        val match = SURAH_AYAH_REGEX.find(item.sourceEn) ?: return null
        val surahNum = match.groupValues[1].toIntOrNull() ?: return null
        val ayahNum = match.groupValues[2].toIntOrNull() ?: return null
        return ParsedAyahRef(
            surahNumber = surahNum,
            ayahNumber = ayahNum,
            surahNameBn = extractSurahName(item.sourceBn, fallback = "সূরা ${BanglaUtils.toBanglaNumber(surahNum)}"),
            surahNameEn = extractSurahName(item.sourceEn, fallback = "Surah $surahNum"),
            surahNameHi = extractSurahName(item.sourceHi.ifBlank { item.sourceEn }, fallback = "सूरह ${BanglaUtils.toHindiNumber(surahNum)}")
        )
    }

    private fun extractSurahName(source: String, fallback: String): String {
        val afterDash = when {
            source.contains("—") -> source.substringAfter("—")
            source.contains(" - ") -> source.substringAfter(" - ")
            else -> source
        }.trim()
        val stripped = TRAILING_REF_REGEX.replace(afterDash, "").trim()
        return stripped.ifBlank { fallback }
    }

    private fun endsWithSentenceTerminal(text: String): Boolean {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return true
        val last = trimmed.last()
        return last == '.' || last == '?' || last == '!' || last == '।' || last == '"' || last == '”'
    }

    /**
     * Builds a contiguous single-surah Quran passage starting with [startAyah] and appending
     * consecutive following ayats (`n+1, n+2, ...`) from `ayahs_catalog.json` until the meaning
     * is complete (typically 1–3 following ayats, up to 5 total for very short ayats).
     *
     * Rules strictly enforced:
     * - NEVER skips an ayah number (`n+1` must exist in `ayahs_catalog.json`).
     * - NEVER jumps to another surah.
     * - NEVER invents ayats not present in `ayahs_catalog.json`.
     * - NEVER modifies `ayahs_catalog.json` or daily rotation order.
     */
    fun buildAyahPassage(startAyah: DailyAyahItem): DailyAyahPassage {
        // Ensure catalog & surah index are loaded
        if (ayahsBySurahAndNumber.isEmpty()) {
            AYAHS
        }
        val ref = parseAyahReference(startAyah)
            ?: return DailyAyahPassage(
                ayahs = listOf(startAyah),
                surahNumber = 0,
                startAyahNumber = 0,
                endAyahNumber = 0,
                surahNameBn = startAyah.sourceBn,
                surahNameEn = startAyah.sourceEn,
                surahNameHi = startAyah.sourceHi.ifBlank { startAyah.sourceEn }
            )

        val surahMap = ayahsBySurahAndNumber[ref.surahNumber].orEmpty()
        val collected = mutableListOf(startAyah)
        var currentNum = ref.ayahNumber
        var totalEnglishLen = startAyah.english.trim().length

        // Already a long, self-contained single ayat (e.g. Ayat al-Kursi) ending cleanly?
        val isAlreadyLongCompleteVerse = totalEnglishLen >= 340 && endsWithSentenceTerminal(startAyah.english)
        if (!isAlreadyLongCompleteVerse) {
            while (collected.size < MAX_PASSAGE_AYAHS) {
                val nextItem = surahMap[currentNum + 1] ?: break
                val nextLen = nextItem.english.trim().length
                // Always include at least 1 following ayat for short/medium ayats unless adding it would blow past the readability cap
                val needsMoreForCompleteness =
                    collected.size == 1 ||
                        totalEnglishLen < TARGET_MIN_ENGLISH_CHARS ||
                        !endsWithSentenceTerminal(collected.last().english)
                if (!needsMoreForCompleteness) break
                if (collected.size >= 2 && totalEnglishLen + nextLen > MAX_PASSAGE_ENGLISH_CHARS &&
                    endsWithSentenceTerminal(collected.last().english)
                ) {
                    break
                }
                collected.add(nextItem)
                currentNum += 1
                totalEnglishLen += nextLen
                // Stop once we have a solid 2–4 ayat passage ending cleanly on a complete sentence
                if (collected.size >= 2 &&
                    totalEnglishLen >= TARGET_MIN_ENGLISH_CHARS &&
                    endsWithSentenceTerminal(nextItem.english)
                ) {
                    break
                }
            }
        }

        return DailyAyahPassage(
            ayahs = collected,
            surahNumber = ref.surahNumber,
            startAyahNumber = ref.ayahNumber,
            endAyahNumber = currentNum,
            surahNameBn = ref.surahNameBn,
            surahNameEn = ref.surahNameEn,
            surahNameHi = ref.surahNameHi
        )
    }

    /**
     * Builds a contiguous same-surah Ayah passage honoring the user's [length] choice (v1.16):
     * - [AyahPassageLength.ONE]: exact single ayat (`startAyah` only).
     * - [AyahPassageLength.THREE]: `startAyah` + up to next 2 consecutive ayats in the same surah.
     * - [AyahPassageLength.FIVE]: `startAyah` + up to next 4 consecutive ayats in the same surah.
     * - [AyahPassageLength.FULL]: existing full v1.13 passage expansion.
     * Never crosses surah boundaries and never invents ayats outside `ayahs_catalog.json`.
     */
    fun buildAyahPassage(
        startAyah: DailyAyahItem,
        length: AyahPassageLength
    ): DailyAyahPassage {
        if (length == AyahPassageLength.FULL) {
            return buildAyahPassage(startAyah)
        }
        val ref = parseAyahReference(startAyah)
            ?: return DailyAyahPassage(
                ayahs = listOf(startAyah),
                surahNumber = 0,
                startAyahNumber = 0,
                endAyahNumber = 0,
                surahNameBn = startAyah.sourceBn,
                surahNameEn = startAyah.sourceEn,
                surahNameHi = startAyah.source(LANG_HI)
            )
        val targetCount = (length.maxCount ?: 1).coerceAtLeast(1)
        if (targetCount == 1) {
            return DailyAyahPassage(
                ayahs = listOf(startAyah),
                surahNumber = ref.surahNumber,
                startAyahNumber = ref.ayahNumber,
                endAyahNumber = ref.ayahNumber,
                surahNameBn = ref.surahNameBn,
                surahNameEn = ref.surahNameEn,
                surahNameHi = ref.surahNameHi,
                requestedCount = 1
            )
        }

        if (ayahsBySurahAndNumber.isEmpty()) {
            AYAHS
        }
        val surahMap = ayahsBySurahAndNumber[ref.surahNumber]
        val collected = ArrayList<DailyAyahItem>(targetCount).apply { add(startAyah) }
        var currentNum = ref.ayahNumber
        if (surahMap != null) {
            while (collected.size < targetCount) {
                val nextNum = currentNum + 1
                val nextAyah = surahMap[nextNum] ?: break
                collected.add(nextAyah)
                currentNum = nextNum
            }
        }
        return DailyAyahPassage(
            ayahs = collected,
            surahNumber = ref.surahNumber,
            startAyahNumber = ref.ayahNumber,
            endAyahNumber = currentNum,
            surahNameBn = ref.surahNameBn,
            surahNameEn = ref.surahNameEn,
            surahNameHi = ref.surahNameHi,
            requestedCount = targetCount
        )
    }

    /**
     * Conservative Tajweed recitation duration estimate for a single ayat based on Arabic character
     * count (~11.5 Arabic chars/sec + 0.6s natural breath/pause). Used to pre-extend Ayah video
     * passages toward the ~30-second minimum before downloading real EveryAyah MP3 files.
     */
    fun estimateAyahRecitationSeconds(item: DailyAyahItem): Double {
        val cleanLen = item.arabic.trim().length
        return (cleanLen / 11.5).coerceAtLeast(3.2) + 0.6
    }

    fun estimatePassageRecitationSeconds(passage: DailyAyahPassage): Double {
        return passage.ayahs.sumOf { estimateAyahRecitationSeconds(it) }
    }

    /**
     * Appends the single next consecutive ayat (`endAyahNumber + 1`) from the SAME surah in
     * `ayahs_catalog.json` if present (never skipping ayats, never jumping surahs, never inventing).
     * Returns null when the next ayat does not exist in `ayahs_catalog.json` or when [maxAyahs] is reached.
     */
    fun extendPassageByOneAyah(
        passage: DailyAyahPassage,
        maxAyahs: Int = 12
    ): DailyAyahPassage? {
        if (passage.surahNumber <= 0 || passage.endAyahNumber <= 0) return null
        if (passage.ayahs.size >= maxAyahs) return null
        if (ayahsBySurahAndNumber.isEmpty()) {
            AYAHS
        }
        val surahMap = ayahsBySurahAndNumber[passage.surahNumber] ?: return null
        val nextNum = passage.endAyahNumber + 1
        val nextAyah = surahMap[nextNum] ?: return null
        return passage.copy(
            ayahs = passage.ayahs + nextAyah,
            endAyahNumber = nextNum
        )
    }

    /**
     * Builds a contiguous same-surah Ayah passage specifically for Ayah videos (v1.14 + v1.16):
     * - When [length] is [AyahPassageLength.FULL], starts from [buildAyahPassage] and appends
     *   consecutive following ayats until estimated recitation reaches >= [minTargetSeconds] (~30s).
     * - When [length] is `1`, `3`, or `5`, returns the exact selected ayats without padding or extending.
     */
    fun buildAyahPassageForVideo(
        startAyah: DailyAyahItem,
        minTargetSeconds: Double = 30.0,
        maxAyahs: Int = 12,
        length: AyahPassageLength = AyahPassageLength.FULL
    ): DailyAyahPassage {
        if (length != AyahPassageLength.FULL) {
            return buildAyahPassage(startAyah, length)
        }
        var passage = buildAyahPassage(startAyah)
        while (estimatePassageRecitationSeconds(passage) < minTargetSeconds && passage.ayahs.size < maxAyahs) {
            val extended = extendPassageByOneAyah(passage, maxAyahs = maxAyahs) ?: break
            passage = extended
        }
        return passage
    }

    fun hadithsForBook(book: HadithBook): List<DailyHadithItem> {
        return HADITHS.filter { HadithBook.fromSourceEn(it.sourceEn) == book }
    }

    fun hadithBookCounts(): Map<HadithBook, Int> {
        val grouped = HADITHS.groupBy { HadithBook.fromSourceEn(it.sourceEn) }
        return HadithBook.entries.associateWith { book -> grouped[book]?.size ?: 0 }
    }

    val HADITHS: List<DailyHadithItem>
        get() = cachedHadiths ?: loadFromJvmFallbackOrEmptyHadiths()

    val AYAHS: List<DailyAyahItem>
        get() = cachedAyahs ?: loadFromJvmFallbackOrEmptyAyahs()

    fun initialize(context: Context) {
        if (cachedHadiths != null && cachedAyahs != null && expansionLoaded) return
        synchronized(this) {
            if (cachedHadiths == null) {
                val parsed = context.assets.open(HADITHS_ASSET_FILE).use { parseHadithsJson(it) }
                setHadithsInternal(parsed)
            }
            if (cachedAyahs == null) {
                val parsed = context.assets.open(AYAHS_ASSET_FILE).use { parseAyahsJson(it) }
                setAyahsInternal(parsed)
            }
            if (!expansionLoaded) {
                val expansion = runCatching {
                    context.assets.open(QURAN_PASSAGE_EXPANSION_ASSET_FILE).use { parseAyahsJson(it) }
                }.getOrDefault(emptyList())
                mergeExpansionAyahsIntoIndex(expansion)
            }
        }
    }

    @Volatile
    private var expansionLoaded: Boolean = false

    private fun setHadithsInternal(list: List<DailyHadithItem>) {
        cachedHadiths = list
        specialHadithByTag = list.mapNotNull { item ->
            item.specialDay?.takeIf { it.isNotBlank() }?.let { it to item }
        }.toMap()
    }

    private fun setAyahsInternal(list: List<DailyAyahItem>) {
        cachedAyahs = list
        specialAyahByTag = list.mapNotNull { item ->
            item.specialDay?.takeIf { it.isNotBlank() }?.let { it to item }
        }.toMap()
        val index = HashMap<Int, HashMap<Int, DailyAyahItem>>()
        for (item in list) {
            val ref = parseAyahReference(item) ?: continue
            index.getOrPut(ref.surahNumber) { HashMap() }.putIfAbsent(ref.ayahNumber, item)
        }
        ayahsBySurahAndNumber = index
    }

    private fun mergeExpansionAyahsIntoIndex(expansion: List<DailyAyahItem>) {
        if (expansion.isEmpty()) {
            expansionLoaded = true
            return
        }
        val merged = HashMap<Int, HashMap<Int, DailyAyahItem>>(ayahsBySurahAndNumber.size + 16)
        ayahsBySurahAndNumber.forEach { (surah, map) ->
            merged[surah] = HashMap(map)
        }
        for (item in expansion) {
            val ref = parseAyahReference(item) ?: continue
            merged.getOrPut(ref.surahNumber) { HashMap() }.putIfAbsent(ref.ayahNumber, item)
        }
        ayahsBySurahAndNumber = merged
        expansionLoaded = true
    }

    private fun loadFromJvmFallbackOrEmptyHadiths(): List<DailyHadithItem> {
        synchronized(this) {
            cachedHadiths?.let { return it }
            val candidates = listOf(
                File("app/src/main/assets/$HADITHS_ASSET_FILE"),
                File("src/main/assets/$HADITHS_ASSET_FILE")
            )
            val file = candidates.firstOrNull { it.exists() }
            if (file != null) {
                val parsed = file.inputStream().use { parseHadithsJson(it) }
                setHadithsInternal(parsed)
                return parsed
            }
            return emptyList()
        }
    }

    private fun loadFromJvmFallbackOrEmptyAyahs(): List<DailyAyahItem> {
        synchronized(this) {
            if (cachedAyahs != null && expansionLoaded) return cachedAyahs!!
            if (cachedAyahs == null) {
                val candidates = listOf(
                    File("app/src/main/assets/$AYAHS_ASSET_FILE"),
                    File("src/main/assets/$AYAHS_ASSET_FILE")
                )
                val file = candidates.firstOrNull { it.exists() }
                if (file != null) {
                    val parsed = file.inputStream().use { parseAyahsJson(it) }
                    setAyahsInternal(parsed)
                }
            }
            if (!expansionLoaded) {
                val expCandidates = listOf(
                    File("app/src/main/assets/$QURAN_PASSAGE_EXPANSION_ASSET_FILE"),
                    File("src/main/assets/$QURAN_PASSAGE_EXPANSION_ASSET_FILE")
                )
                val expFile = expCandidates.firstOrNull { it.exists() }
                val expansion = if (expFile != null) {
                    runCatching { expFile.inputStream().use { parseAyahsJson(it) } }.getOrDefault(emptyList())
                } else {
                    emptyList()
                }
                mergeExpansionAyahsIntoIndex(expansion)
            }
            return cachedAyahs ?: emptyList()
        }
    }

    internal fun parseHadithsJson(input: InputStream): List<DailyHadithItem> {
        val text = input.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val arr = JSONArray(text)
        val result = ArrayList<DailyHadithItem>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val special = obj.optString("specialDay", "").takeIf { it.isNotBlank() }
            result.add(
                DailyHadithItem(
                    id = obj.getString("id"),
                    arabic = obj.getString("arabic"),
                    bangla = obj.getString("bangla"),
                    english = obj.getString("english"),
                    hindi = obj.optString("hindi", ""),
                    sourceBn = obj.getString("sourceBn"),
                    sourceEn = obj.getString("sourceEn"),
                    sourceHi = obj.optString("sourceHi", ""),
                    narratorBn = obj.getString("narratorBn"),
                    narratorEn = obj.getString("narratorEn"),
                    narratorHi = obj.optString("narratorHi", ""),
                    specialDay = special
                )
            )
        }
        return result
    }

    internal fun parseAyahsJson(input: InputStream): List<DailyAyahItem> {
        val text = input.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val arr = JSONArray(text)
        val result = ArrayList<DailyAyahItem>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val special = obj.optString("specialDay", "").takeIf { it.isNotBlank() }
            result.add(
                DailyAyahItem(
                    id = obj.getString("id"),
                    arabic = obj.getString("arabic"),
                    bangla = obj.getString("bangla"),
                    english = obj.getString("english"),
                    hindi = obj.optString("hindi", ""),
                    sourceBn = obj.getString("sourceBn"),
                    sourceEn = obj.getString("sourceEn"),
                    sourceHi = obj.optString("sourceHi", ""),
                    specialDay = special
                )
            )
        }
        return result
    }

    fun toDhakaCalendar(source: Calendar): Calendar {
        return Calendar.getInstance(DHAKA_TIMEZONE).apply {
            timeInMillis = source.timeInMillis
        }
    }

    fun slotFor(calendar: Calendar): InspirationSlot {
        val dhaka = toDhakaCalendar(calendar)
        val hour = dhaka.get(Calendar.HOUR_OF_DAY)
        return when {
            hour in 5..7 -> InspirationSlot.SLOT_1
            hour in 8..10 -> InspirationSlot.SLOT_2
            else -> InspirationSlot.SLOT_3
        }
    }

    fun logicalDayCalendar(calendar: Calendar): Calendar {
        val dhaka = toDhakaCalendar(calendar)
        if (dhaka.get(Calendar.HOUR_OF_DAY) < 5) {
            dhaka.add(Calendar.DAY_OF_YEAR, -1)
        }
        return dhaka
    }

    fun catalogIndexFor(dayOfYear: Int, slot: InspirationSlot): Int {
        val normalizedDay = if (dayOfYear >= 366) 1 else dayOfYear.coerceIn(1, 365)
        return (normalizedDay - 1) * 3 + slot.index
    }

    fun slotKeyFor(calendar: Calendar): String {
        val logical = logicalDayCalendar(calendar)
        val slot = slotFor(calendar)
        return "${dateKeyFor(logical)}_s${slot.index}"
    }

    fun detectSpecialDay(
        logicalDayCal: Calendar,
        hijriDayOffset: Int = 0
    ): SpecialIslamicDay? {
        val hijri = HijriCalendarEngine.fromGregorian(logicalDayCal, hijriDayOffset)
        return when {
            hijri.month == 10 && hijri.day == 1 -> SpecialIslamicDay.EID_UL_FITR
            hijri.month == 12 && hijri.day == 10 -> SpecialIslamicDay.EID_UL_ADHA
            hijri.month == 12 && hijri.day == 9 -> SpecialIslamicDay.ARAFAH
            hijri.month == 9 && hijri.day >= 21 -> SpecialIslamicDay.LAYLATUL_QADR
            hijri.month == 9 -> SpecialIslamicDay.RAMADAN
            hijri.month == 8 && hijri.day == 15 -> SpecialIslamicDay.SHAB_E_BARAT
            hijri.month == 1 && (hijri.day == 1 || hijri.day == 10) -> SpecialIslamicDay.MUHARRAM_ASHURA
            logicalDayCal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY -> SpecialIslamicDay.JUMMAH
            else -> null
        }
    }

    fun minutesUntilNextSlot(calendar: Calendar): Int {
        val dhaka = toDhakaCalendar(calendar)
        val hour = dhaka.get(Calendar.HOUR_OF_DAY)
        val minute = dhaka.get(Calendar.MINUTE)
        val nowMinutes = hour * 60 + minute
        val nextBoundaryMinutes = when {
            nowMinutes < 5 * 60 -> 5 * 60
            nowMinutes < 8 * 60 -> 8 * 60
            nowMinutes < 11 * 60 -> 11 * 60
            else -> 24 * 60 + 5 * 60 // 05:00 next morning
        }
        return (nextBoundaryMinutes - nowMinutes).coerceAtLeast(1)
    }

    fun formatNextSlotCountdown(calendar: Calendar, lang: String): String {
        val totalMinutes = minutesUntilNextSlot(calendar)
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        return when (normalizeLanguageCode(lang)) {
            LANG_HI -> when {
                hours > 0 && mins > 0 ->
                    "अगली हदीस: ${BanglaUtils.toHindiNumber(hours)} घंटे ${BanglaUtils.toHindiNumber(mins)} मिनट"
                hours > 0 ->
                    "अगली हदीस: ${BanglaUtils.toHindiNumber(hours)} घंटे"
                else ->
                    "अगली हदीस: ${BanglaUtils.toHindiNumber(mins)} मिनट"
            }
            LANG_BN -> formatNextSlotCountdown(calendar, isEnglish = false)
            else -> formatNextSlotCountdown(calendar, isEnglish = true)
        }
    }

    fun formatNextSlotCountdown(calendar: Calendar, isEnglish: Boolean): String {
        val totalMinutes = minutesUntilNextSlot(calendar)
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        return if (isEnglish) {
            when {
                hours > 0 && mins > 0 -> "Next Hadith: ${hours}h ${mins}m"
                hours > 0 -> "Next Hadith: ${hours}h"
                else -> "Next Hadith: ${mins}m"
            }
        } else {
            when {
                hours > 0 && mins > 0 ->
                    "পরের হাদিস: ${BanglaUtils.toBanglaNumber(hours)} ঘণ্টা ${BanglaUtils.toBanglaNumber(mins)} মিনিট"
                hours > 0 ->
                    "পরের হাদিস: ${BanglaUtils.toBanglaNumber(hours)} ঘণ্টা"
                else ->
                    "পরের হাদিস: ${BanglaUtils.toBanglaNumber(mins)} মিনিট"
            }
        }
    }

    fun dateKeyFor(calendar: Calendar): String {
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun forDate(
        calendar: Calendar,
        hijriDayOffset: Int = 0,
        daysAgo: Int = 0,
        forcedSlot: InspirationSlot? = null
    ): DailyInspirationEntry {
        val hadiths = HADITHS
        val ayahs = AYAHS
        check(hadiths.isNotEmpty() && ayahs.isNotEmpty()) {
            "DailyInspirationCatalog not initialized — call DailyInspirationCatalog.initialize(context) first"
        }

        val slot = forcedSlot ?: slotFor(calendar)
        val logicalCal = if (forcedSlot != null) toDhakaCalendar(calendar) else logicalDayCalendar(calendar)
        val dayOfYear = logicalCal.get(Calendar.DAY_OF_YEAR)
        val baseIndex = catalogIndexFor(dayOfYear, slot)

        val specialDay = if (slot == InspirationSlot.SLOT_1) {
            detectSpecialDay(logicalCal, hijriDayOffset)
        } else {
            null
        }

        val hadith = specialDay?.let { specialHadithByTag[it.tag] }
            ?: hadiths[Math.floorMod(baseIndex, hadiths.size)]
        val ayah = specialDay?.let { specialAyahByTag[it.tag] }
            ?: ayahs[Math.floorMod(baseIndex, ayahs.size)]

        return DailyInspirationEntry(
            dateKey = dateKeyFor(logicalCal),
            daysAgo = daysAgo,
            gregorianDateBn = BanglaUtils.getGregorianDate(logicalCal, LANG_BN),
            gregorianDateEn = BanglaUtils.getGregorianDate(logicalCal, LANG_EN),
            gregorianDateHi = BanglaUtils.getGregorianDate(logicalCal, LANG_HI),
            hijriDateBn = BanglaUtils.getHijriDate(logicalCal, LANG_BN, hijriDayOffset),
            hijriDateEn = BanglaUtils.getHijriDate(logicalCal, LANG_EN, hijriDayOffset),
            hijriDateHi = BanglaUtils.getHijriDate(logicalCal, LANG_HI, hijriDayOffset),
            hadith = hadith,
            ayah = ayah,
            slot = slot,
            specialDay = specialDay
        )
    }

    fun todayAndPreviousSevenDays(
        todayCalendar: Calendar,
        hijriDayOffset: Int = 0
    ): List<DailyInspirationEntry> {
        val todayEntry = forDate(todayCalendar, hijriDayOffset = hijriDayOffset, daysAgo = 0)
        val logicalToday = logicalDayCalendar(todayCalendar)
        val pastEntries = (1..7).map { offset ->
            val cal = (logicalToday.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -offset)
                set(Calendar.HOUR_OF_DAY, 6)
                set(Calendar.MINUTE, 0)
            }
            forDate(
                calendar = cal,
                hijriDayOffset = hijriDayOffset,
                daysAgo = offset,
                forcedSlot = InspirationSlot.SLOT_1
            )
        }
        return listOf(todayEntry) + pastEntries
    }

    /**
     * Searches across all 1,095 verified hadiths in all 7 books by topic/keyword across
     * Bangla, English, Hindi, Arabic, source, and narrator text (v1.20 Feature 5).
     */
    fun searchAllHadiths(query: String): List<DailyHadithItem> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val tokens = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }
        return HADITHS.filter { item ->
            tokens.all { token ->
                item.bangla.contains(token, ignoreCase = true) ||
                    item.english.contains(token, ignoreCase = true) ||
                    item.hindi.contains(token, ignoreCase = true) ||
                    item.arabic.contains(token, ignoreCase = true) ||
                    item.sourceBn.contains(token, ignoreCase = true) ||
                    item.sourceEn.contains(token, ignoreCase = true) ||
                    item.sourceHi.contains(token, ignoreCase = true) ||
                    item.narratorBn.contains(token, ignoreCase = true) ||
                    item.narratorEn.contains(token, ignoreCase = true) ||
                    item.narratorHi.contains(token, ignoreCase = true)
            }
        }
    }
}
