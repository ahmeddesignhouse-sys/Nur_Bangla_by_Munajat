package com.example.util

import android.content.Context
import org.json.JSONArray

enum class QuizCategory(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val titleHi: String
) {
    ALL("all", "সব বিভাগ", "All", "सभी"),
    QURAN("quran", "কুরআন", "Quran", "क़ुरआन"),
    HADITH("hadith", "হাদিস", "Hadith", "हदीस"),
    SEERAH("seerah", "সীরাত", "Seerah", "सीरत"),
    FIQH("fiqh", "ফিকহ", "Fiqh", "फ़िक़्ह"),
    DAILY_LIFE("daily_life", "দৈনন্দিন জীবন", "Daily Life", "दैनिक जीवन");

    fun title(lang: String): String = tr(lang, titleBn, titleEn, titleHi)

    companion object {
        fun fromId(id: String): QuizCategory = entries.firstOrNull { it.id == id } ?: QURAN
    }
}

data class IslamicQuizQuestion(
    val id: String,
    val category: QuizCategory,
    val questionBn: String,
    val questionEn: String,
    val optionsBn: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val sourceBn: String,
    val sourceEn: String,
    val explanationBn: String,
    val explanationEn: String
) {
    fun question(lang: String): String = if (isBanglaLang(lang)) questionBn else questionEn
    fun options(lang: String): List<String> = if (isBanglaLang(lang)) optionsBn else optionsEn
    fun source(lang: String): String = if (isBanglaLang(lang)) sourceBn else sourceEn
    fun explanation(lang: String): String = if (isBanglaLang(lang)) explanationBn else explanationEn
    fun correctAnswerText(lang: String): String = options(lang).getOrElse(correctIndex) { "" }
}

object IslamicQuizRepository {
    @Volatile
    private var cached: List<IslamicQuizQuestion>? = null

    fun loadQuestions(context: Context): List<IslamicQuizQuestion> {
        cached?.let { return it }
        val jsonText = context.assets.open("islamic_quiz.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(jsonText)
        val list = ArrayList<IslamicQuizQuestion>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val optsBnArr = obj.getJSONArray("optionsBn")
            val optsEnArr = obj.getJSONArray("optionsEn")
            val optsBn = List(optsBnArr.length()) { idx -> optsBnArr.getString(idx) }
            val optsEn = List(optsEnArr.length()) { idx -> optsEnArr.getString(idx) }
            list.add(
                IslamicQuizQuestion(
                    id = obj.getString("id"),
                    category = QuizCategory.fromId(obj.getString("category")),
                    questionBn = obj.getString("questionBn"),
                    questionEn = obj.getString("questionEn"),
                    optionsBn = optsBn,
                    optionsEn = optsEn,
                    correctIndex = obj.getInt("correctIndex"),
                    sourceBn = obj.getString("sourceBn"),
                    sourceEn = obj.getString("sourceEn"),
                    explanationBn = obj.getString("explanationBn"),
                    explanationEn = obj.getString("explanationEn")
                )
            )
        }
        cached = list
        return list
    }

    fun filterByCategory(all: List<IslamicQuizQuestion>, category: QuizCategory): List<IslamicQuizQuestion> =
        if (category == QuizCategory.ALL) all else all.filter { it.category == category }
}
