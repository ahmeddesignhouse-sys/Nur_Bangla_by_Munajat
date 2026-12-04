package com.example.util

import android.content.Context
import org.json.JSONArray

data class RuqyahItem(
    val id: String,
    val category: String,
    val titleBn: String,
    val titleEn: String,
    val benefitBn: String,
    val benefitEn: String,
    val whenBn: String,
    val whenEn: String,
    val howBn: String,
    val howEn: String,
    val translationBn: String,
    val translationEn: String,
    val transliterationBn: String,
    val transliterationEn: String,
    val arabic: String,
    val sourceBn: String,
    val sourceEn: String
) {
    fun title(lang: String): String = if (isBanglaLang(lang)) titleBn else titleEn
    fun benefit(lang: String): String = if (isBanglaLang(lang)) benefitBn else benefitEn
    fun whenToRead(lang: String): String = if (isBanglaLang(lang)) whenBn else whenEn
    fun howToRead(lang: String): String = if (isBanglaLang(lang)) howBn else howEn
    fun translation(lang: String): String = if (isBanglaLang(lang)) translationBn else translationEn
    fun transliteration(lang: String): String = if (isBanglaLang(lang)) transliterationBn else transliterationEn
    fun source(lang: String): String = if (isBanglaLang(lang)) sourceBn else sourceEn
}

object RuqyahRepository {
    @Volatile
    private var cached: List<RuqyahItem>? = null

    fun loadAll(context: Context): List<RuqyahItem> {
        cached?.let { return it }
        val text = context.assets.open("ruqyah_catalog.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(text)
        val result = ArrayList<RuqyahItem>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            result.add(
                RuqyahItem(
                    id = o.getString("id"),
                    category = o.getString("category"),
                    titleBn = o.getString("titleBn"),
                    titleEn = o.getString("titleEn"),
                    benefitBn = o.getString("benefitBn"),
                    benefitEn = o.getString("benefitEn"),
                    whenBn = o.getString("whenBn"),
                    whenEn = o.getString("whenEn"),
                    howBn = o.getString("howBn"),
                    howEn = o.getString("howEn"),
                    translationBn = o.getString("translationBn"),
                    translationEn = o.getString("translationEn"),
                    transliterationBn = o.getString("transliterationBn"),
                    transliterationEn = o.getString("transliterationEn"),
                    arabic = o.getString("arabic"),
                    sourceBn = o.getString("sourceBn"),
                    sourceEn = o.getString("sourceEn")
                )
            )
        }
        cached = result
        return result
    }
}
