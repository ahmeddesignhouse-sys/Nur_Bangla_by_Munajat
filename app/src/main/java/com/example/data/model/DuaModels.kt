package com.example.data.model

import com.example.util.LANG_BN
import com.example.util.LANG_HI
import com.example.util.normalizeLanguageCode

/**
 * Dua & Special Amal categories ordered with the primary special Islamic occasions first
 * (Jumu'ah, Ramadan, Laylatul Qadr, Eid al-Fitr, Eid al-Adha, Hajj & Dhul-Hijjah 8th–13th,
 * Ashura & First 10 Days of Dhul-Hijjah), followed by daily adhkar and life occasions.
 */
enum class DuaCategory(
    val key: String,
    val titleBn: String,
    val titleEn: String,
    val titleHi: String
) {
    JUMUAH("jumuah", "জুমা ও শুক্রবার", "Jumu'ah (Friday)", "जुमा (शुक्रवार)"),
    RAMADAN("ramadan", "রমজান ও রোজা", "Ramadan", "रमज़ान व रोज़ा"),
    LAYLATUL_QADR("laylatul_qadr", "লাইলাতুল কদর", "Laylatul Qadr", "लैलतुल क़द्र"),
    EID_AL_FITR("eid_fitr", "ঈদুল ফিতর", "Eid al-Fitr", "ईद-उल-फ़ित्र"),
    EID_AL_ADHA("eid_adha", "ঈদুল আযহা ও কুরবানী", "Eid al-Adha", "ईद-उल-अज़हा"),
    HAJJ_UMRAH("hajj_umrah", "হজ ও যিলহজ্জ (৮–১৩)", "Hajj & Dhul-Hijjah", "हज व ज़िलहिज्जा"),
    SPECIAL_DAYS("special_days", "আশুরা ও যিলহজ্জের প্রথম ১০ দিন", "Ashura & Dhul-Hijjah", "आशूरा व ज़िलहिज्जा"),
    INSIDE_SALAH("inside_salah", "নামাজের ভেতরের দোয়া ও সূরা", "Inside Salah (Prayer)", "नमाज़ के अंदर की दुआएं"),
    MORNING("morning", "সকালের আজকার", "Morning", "सुबह के अज़कार"),
    EVENING("evening", "সন্ধ্যার আজকার", "Evening", "शाम के अज़कार"),
    AFTER_PRAYER("after_prayer", "নামাজের পর", "After Prayer", "नमाज़ के बाद"),
    BEFORE_SLEEP("before_sleep", "ঘুমানোর আগে", "Before Sleep", "सोने से पहले"),
    MOSQUE("mosque", "মসজিদ ও আযান", "Mosque", "मस्जिद व अज़ान"),
    HOME("home", "ঘরে প্রবেশ ও বের হওয়া", "Entering/Leaving Home", "घर में आना-जाना"),
    WUDU("wudu", "ওযুর দোয়া", "Wudu", "वुज़ू की दुआ"),
    EATING("eating", "খাওয়া-দাওয়া", "Eating", "खाना-पीना"),
    TRAVEL("travel", "সফর ও যাত্রা", "Travel", "सफ़र"),
    HARDSHIP("hardship", "বিপদ ও দুশ্চিন্তা", "Hardship", "मुश्किल व परेशानी"),
    HEALTH_RAIN("health_rain", "অসুস্থতা ও বৃষ্টি", "Illness & Rain", "बीमारी व बारिश"),
    FAMILY("family", "বিবাহ ও নবজাতক", "Marriage & New Baby", "विवाह व नवजात"),
    STUDY_EXAM("study_exam", "পড়াশোনা ও পরীক্ষা", "Study & Exam", "पढ़ाई व परीक्षा"),
    GRATITUDE("gratitude", "শোকর ও কৃতজ্ঞতা", "Gratitude", "शुक्र व कृतज्ञता");

    fun title(isEnglish: Boolean): String = if (isEnglish) titleEn else titleBn

    fun title(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> titleBn
        LANG_HI -> titleHi
        else -> titleEn
    }

    /**
     * Category-specific hashtag appended to Dua shares alongside the core Nur Bangla Dua hashtags.
     */
    val shareHashtag: String
        get() = when (this) {
            JUMUAH -> "#Jumuah"
            RAMADAN -> "#Ramadan"
            LAYLATUL_QADR -> "#LaylatulQadr"
            EID_AL_FITR -> "#EidAlFitr"
            EID_AL_ADHA -> "#EidAlAdha"
            HAJJ_UMRAH -> "#HajjUmrah"
            SPECIAL_DAYS -> "#DhulHijjah"
            INSIDE_SALAH -> "#Salah"
            MORNING -> "#MorningAdhkar"
            EVENING -> "#EveningAdhkar"
            AFTER_PRAYER -> "#AfterSalah"
            BEFORE_SLEEP -> "#SleepDua"
            MOSQUE -> "#MasjidDua"
            HOME -> "#HomeDua"
            WUDU -> "#WuduDua"
            EATING -> "#EatingDua"
            TRAVEL -> "#TravelDua"
            HARDSHIP -> "#DuaForEase"
            HEALTH_RAIN -> "#ShifaDua"
            FAMILY -> "#FamilyDua"
            STUDY_EXAM -> "#KnowledgeDua"
            GRATITUDE -> "#Alhamdulillah"
        }

    companion object {
        fun fromKey(key: String): DuaCategory = when {
            key.equals("eid", ignoreCase = true) -> EID_AL_FITR
            else -> entries.find { it.key.equals(key, ignoreCase = true) } ?: MORNING
        }
    }
}

data class DuaItem(
    val id: String,
    val category: DuaCategory,
    val titleBn: String,
    val titleEn: String,
    val titleHi: String = "",
    val arabic: String,
    val transliteration: String,
    val transliterationBn: String = "",
    val transliterationHi: String = "",
    val meaningBn: String,
    val meaningEn: String,
    val meaningHi: String = "",
    val whenToReadBn: String = "",
    val whenToReadEn: String = "",
    val whenToReadHi: String = "",
    val howToDoBn: String = "",
    val howToDoEn: String = "",
    val howToDoHi: String = "",
    val benefitBn: String = "",
    val benefitEn: String = "",
    val benefitHi: String = "",
    val referenceBn: String,
    val referenceEn: String,
    val referenceHi: String = ""
) {
    fun title(isEnglish: Boolean): String = if (isEnglish) titleEn else titleBn
    fun meaning(isEnglish: Boolean): String = if (isEnglish) meaningEn else meaningBn
    fun reference(isEnglish: Boolean): String = if (isEnglish) referenceEn else referenceBn

    fun title(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> titleBn
        LANG_HI -> titleHi.ifBlank { titleEn }
        else -> titleEn
    }

    /**
     * Returns transliteration strictly in the app-selected language's script:
     * - Bangla (`bn`): Bangla script
     * - English (`en`): Latin script
     * - Hindi (`hi`): Devanagari script
     */
    fun transliteration(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> transliterationBn.ifBlank { transliteration }
        LANG_HI -> transliterationHi.ifBlank { transliteration }
        else -> transliteration
    }

    fun meaning(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> meaningBn
        LANG_HI -> meaningHi.ifBlank { meaningEn }
        else -> meaningEn
    }

    fun whenToRead(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> whenToReadBn
        LANG_HI -> whenToReadHi.ifBlank { whenToReadEn }
        else -> whenToReadEn
    }

    fun howToDo(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> howToDoBn
        LANG_HI -> howToDoHi.ifBlank { howToDoEn }
        else -> howToDoEn
    }

    fun benefit(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> benefitBn
        LANG_HI -> benefitHi.ifBlank { benefitEn }
        else -> benefitEn
    }

    fun hasGuidance(lang: String): Boolean =
        whenToRead(lang).isNotBlank() || howToDo(lang).isNotBlank() || benefit(lang).isNotBlank()

    fun hasWhenOrHow(lang: String): Boolean =
        whenToRead(lang).isNotBlank() || howToDo(lang).isNotBlank()

    fun reference(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> referenceBn
        LANG_HI -> referenceHi.ifBlank { referenceEn }
        else -> referenceEn
    }
}
