package com.example.data.model

import com.example.util.LANG_BN
import com.example.util.LANG_HI
import com.example.util.isBanglaLang
import com.example.util.normalizeLanguageCode

enum class DuaCategory(
    val key: String,
    val titleBn: String,
    val titleEn: String,
    val titleHi: String
) {
    MORNING("morning", "সকালের আজকার", "Morning", "सुबह के अज़कार"),
    EVENING("evening", "সন্ধ্যার আজকার", "Evening", "शाम के अज़कार"),
    AFTER_PRAYER("after_prayer", "নামাজের পর", "After Prayer", "नमाज़ के बाद"),
    BEFORE_SLEEP("before_sleep", "ঘুমানোর আগে", "Before Sleep", "सोने से पहले"),
    TRAVEL("travel", "সফর ও যাত্রা", "Travel", "सफ़र"),
    EATING("eating", "খাওয়া-দাওয়া", "Eating", "खाना-पीना"),
    HARDSHIP("hardship", "বিপদ ও দুশ্চিন্তা", "Hardship", "मुश्किल व परेशानी"),
    HOME("home", "ঘরে প্রবেশ ও বের হওয়া", "Entering/Leaving Home", "घर में आना-जाना"),
    WUDU("wudu", "ওযুর দোয়া", "Wudu", "वुज़ू की दुआ"),
    RAMADAN("ramadan", "রমজান ও রোজা", "Ramadan", "रमज़ान व रोज़ा");

    fun title(isEnglish: Boolean): String = if (isEnglish) titleEn else titleBn

    fun title(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> titleBn
        LANG_HI -> titleHi
        else -> titleEn
    }

    companion object {
        fun fromKey(key: String): DuaCategory =
            entries.find { it.key.equals(key, ignoreCase = true) } ?: MORNING
    }
}

data class DuaItem(
    val id: String,
    val category: DuaCategory,
    val titleBn: String,
    val titleEn: String,
    val arabic: String,
    val transliteration: String,
    val meaningBn: String,
    val meaningEn: String,
    val referenceBn: String,
    val referenceEn: String
) {
    fun title(isEnglish: Boolean): String = if (isEnglish) titleEn else titleBn
    fun meaning(isEnglish: Boolean): String = if (isEnglish) meaningEn else meaningBn
    fun reference(isEnglish: Boolean): String = if (isEnglish) referenceEn else referenceBn

    fun title(lang: String): String = if (isBanglaLang(lang)) titleBn else titleEn
    fun meaning(lang: String): String = if (isBanglaLang(lang)) meaningBn else meaningEn
    fun reference(lang: String): String = if (isBanglaLang(lang)) referenceBn else referenceEn
}
