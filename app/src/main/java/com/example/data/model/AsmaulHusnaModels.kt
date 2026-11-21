package com.example.data.model

import com.example.util.isBanglaLang

data class AllahName(
    val number: Int,
    val arabic: String,
    val transliteration: String,
    val transliterationBn: String,
    val meaningBn: String,
    val meaningEn: String,
    val detailBn: String,
    val detailEn: String
) {
    fun displayTransliteration(isEnglish: Boolean): String =
        if (isEnglish) transliteration else transliterationBn

    fun meaning(isEnglish: Boolean): String =
        if (isEnglish) meaningEn else meaningBn

    fun detail(isEnglish: Boolean): String =
        if (isEnglish) detailEn else detailBn

    fun displayTransliteration(lang: String): String =
        if (isBanglaLang(lang)) transliterationBn else transliteration

    fun meaning(lang: String): String =
        if (isBanglaLang(lang)) meaningBn else meaningEn

    fun detail(lang: String): String =
        if (isBanglaLang(lang)) detailBn else detailEn
}
