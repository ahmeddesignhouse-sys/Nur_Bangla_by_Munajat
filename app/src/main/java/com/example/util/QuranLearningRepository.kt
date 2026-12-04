package com.example.util

import android.content.Context
import org.json.JSONObject

enum class QuranLearningStage(val labelBn: String, val labelEn: String) {
    FOUNDATION("ভিত্তি ও হরফ", "Letters & Makhraj"),
    VOWELS("হরকত ও তানবিন", "Vowels & Tanween"),
    JOINING("জযম ও তাশদীদ", "Sukun & Shaddah"),
    TAJWEED("তাজবীদ নিয়ম", "Tajweed Rules"),
    PRACTICE("তিলাওয়াত অনুশীলন", "Reading Practice");

    fun label(lang: String): String = tr(lang, labelBn, labelEn)
}

data class QuranLearningItem(
    val arabic: String,
    val translitBn: String,
    val translitEn: String,
    val noteBn: String,
    val noteEn: String
) {
    fun translit(lang: String): String = tr(lang, translitBn, translitEn)
    fun note(lang: String): String = tr(lang, noteBn, noteEn)
}

data class QuranLearningLesson(
    val id: String,
    val stepNumber: Int,
    val stage: QuranLearningStage,
    val titleBn: String,
    val titleEn: String,
    val summaryBn: String,
    val summaryEn: String,
    val items: List<QuranLearningItem>
) {
    fun title(lang: String): String = tr(lang, titleBn, titleEn)
    fun summary(lang: String): String = tr(lang, summaryBn, summaryEn)
}

object QuranLearningRepository {
    @Volatile
    private var cached: List<QuranLearningLesson>? = null

    fun loadLessons(context: Context): List<QuranLearningLesson> {
        cached?.let { return it }
        return synchronized(this) {
            cached?.let { return it }
            val loaded = runCatching {
                val raw = context.assets.open("quran_learning_lessons.json")
                    .bufferedReader().use { it.readText() }
                parseJson(raw)
            }.getOrElse { emptyList() }
            cached = loaded
            loaded
        }
    }

    internal fun parseJson(raw: String): List<QuranLearningLesson> {
        val root = JSONObject(raw)
        val arr = root.optJSONArray("lessons") ?: return emptyList()
        val out = ArrayList<QuranLearningLesson>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val itemsArr = obj.optJSONArray("items") ?: continue
            val items = ArrayList<QuranLearningItem>(itemsArr.length())
            for (j in 0 until itemsArr.length()) {
                val itemObj = itemsArr.optJSONObject(j) ?: continue
                items.add(
                    QuranLearningItem(
                        arabic = itemObj.optString("arabic"),
                        translitBn = itemObj.optString("translitBn"),
                        translitEn = itemObj.optString("translitEn"),
                        noteBn = itemObj.optString("noteBn"),
                        noteEn = itemObj.optString("noteEn")
                    )
                )
            }
            val stage = runCatching {
                QuranLearningStage.valueOf(obj.optString("stage", "FOUNDATION"))
            }.getOrDefault(QuranLearningStage.FOUNDATION)
            out.add(
                QuranLearningLesson(
                    id = obj.optString("id"),
                    stepNumber = obj.optInt("stepNumber", i + 1),
                    stage = stage,
                    titleBn = obj.optString("titleBn"),
                    titleEn = obj.optString("titleEn"),
                    summaryBn = obj.optString("summaryBn"),
                    summaryEn = obj.optString("summaryEn"),
                    items = items
                )
            )
        }
        return out.sortedBy { it.stepNumber }
    }
}
