package com.example.util

import android.content.Context
import org.json.JSONArray

enum class BabyNameGender(val key: String) {
    BOY("boy"),
    GIRL("girl");

    companion object {
        fun fromKey(key: String): BabyNameGender = if (key == "girl") GIRL else BOY
    }
}

data class IslamicBabyName(
    val id: String,
    val gender: BabyNameGender,
    val arabic: String,
    val nameBn: String,
    val nameEn: String,
    val meaningBn: String,
    val meaningEn: String
) {
    fun displayName(lang: String): String = if (isBanglaLang(lang)) nameBn else nameEn
    fun displayMeaning(lang: String): String = if (isBanglaLang(lang)) meaningBn else meaningEn
}

/**
 * Verified Islamic Baby Names catalog (v1.22 Feature 6):
 * 180 boys' names + 170 girls' names, strictly separate from Asmaul Husna (99 Names of Allah).
 */
object IslamicNamesRepository {
    @Volatile
    private var cached: List<IslamicBabyName>? = null

    fun loadAll(context: Context): List<IslamicBabyName> {
        cached?.let { return it }
        val text = context.assets.open("islamic_baby_names.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(text)
        val result = ArrayList<IslamicBabyName>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            result.add(
                IslamicBabyName(
                    id = o.getString("id"),
                    gender = BabyNameGender.fromKey(o.getString("gender")),
                    arabic = o.getString("arabic"),
                    nameBn = o.getString("nameBn"),
                    nameEn = o.getString("nameEn"),
                    meaningBn = o.getString("meaningBn"),
                    meaningEn = o.getString("meaningEn")
                )
            )
        }
        cached = result
        return result
    }

    fun search(
        all: List<IslamicBabyName>,
        genderFilter: BabyNameGender?,
        query: String
    ): List<IslamicBabyName> {
        val byGender = if (genderFilter == null) all else all.filter { it.gender == genderFilter }
        val q = query.trim().lowercase()
        if (q.isEmpty()) return byGender
        return byGender.filter { item ->
            item.nameBn.lowercase().contains(q) ||
                item.nameEn.lowercase().contains(q) ||
                item.meaningBn.lowercase().contains(q) ||
                item.meaningEn.lowercase().contains(q) ||
                item.arabic.contains(q)
        }
    }
}
