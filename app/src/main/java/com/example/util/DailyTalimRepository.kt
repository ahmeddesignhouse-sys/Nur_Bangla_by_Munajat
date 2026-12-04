package com.example.util

import android.content.Context
import org.json.JSONArray
import java.util.Calendar

enum class TalimCategory(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val titleHi: String
) {
    ALL("all", "সব", "All", "सभी"),
    AQEEDAH("aqeedah", "আকীদা", "Aqeedah", "अक़ीदा"),
    IBADAH("ibadah", "ইবাদত", "Ibadah", "इबादत"),
    AKHLAQ("akhlaq", "আখলাক", "Akhlaq", "अख़लाक़"),
    ADAB("adab", "আদব", "Adab", "अदब");

    fun title(lang: String): String = tr(lang, titleBn, titleEn, titleHi)

    companion object {
        fun fromId(id: String): TalimCategory = entries.firstOrNull { it.id == id } ?: AQEEDAH
    }
}

data class DailyTalimLesson(
    val id: String,
    val category: TalimCategory,
    val titleBn: String,
    val titleEn: String,
    val quranRefBn: String,
    val quranRefEn: String,
    val quranTextBn: String,
    val quranTextEn: String,
    val hadithRefBn: String,
    val hadithRefEn: String,
    val hadithTextBn: String,
    val hadithTextEn: String,
    val practiceBn: String,
    val practiceEn: String
) {
    fun title(lang: String): String = if (isBanglaLang(lang)) titleBn else titleEn
    fun quranRef(lang: String): String = if (isBanglaLang(lang)) quranRefBn else quranRefEn
    fun quranText(lang: String): String = if (isBanglaLang(lang)) quranTextBn else quranTextEn
    fun hadithRef(lang: String): String = if (isBanglaLang(lang)) hadithRefBn else hadithRefEn
    fun hadithText(lang: String): String = if (isBanglaLang(lang)) hadithTextBn else hadithTextEn
    fun practice(lang: String): String = if (isBanglaLang(lang)) practiceBn else practiceEn
}

/**
 * Verified Daily Talim catalog (v1.22 Feature 8).
 * Rotates deterministically by calendar date (same pattern as Daily Hadith / Daily Ayah).
 */
object DailyTalimRepository {
    @Volatile
    private var cached: List<DailyTalimLesson>? = null

    fun loadAll(context: Context): List<DailyTalimLesson> {
        cached?.let { return it }
        val text = context.assets.open("daily_talim.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(text)
        val result = ArrayList<DailyTalimLesson>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            result.add(
                DailyTalimLesson(
                    id = o.getString("id"),
                    category = TalimCategory.fromId(o.getString("category")),
                    titleBn = o.getString("titleBn"),
                    titleEn = o.getString("titleEn"),
                    quranRefBn = o.getString("quranRefBn"),
                    quranRefEn = o.getString("quranRefEn"),
                    quranTextBn = o.getString("quranTextBn"),
                    quranTextEn = o.getString("quranTextEn"),
                    hadithRefBn = o.getString("hadithRefBn"),
                    hadithRefEn = o.getString("hadithRefEn"),
                    hadithTextBn = o.getString("hadithTextBn"),
                    hadithTextEn = o.getString("hadithTextEn"),
                    practiceBn = o.getString("practiceBn"),
                    practiceEn = o.getString("practiceEn")
                )
            )
        }
        cached = result
        return result
    }

    fun lessonForDate(all: List<DailyTalimLesson>, calendar: Calendar): DailyTalimLesson {
        val daySeed = calendar.get(Calendar.YEAR) * 366 + calendar.get(Calendar.DAY_OF_YEAR)
        val idx = ((daySeed % all.size) + all.size) % all.size
        return all[idx]
    }
}
