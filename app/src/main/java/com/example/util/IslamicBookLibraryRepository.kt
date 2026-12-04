package com.example.util

import android.content.Context
import org.json.JSONObject

data class IslamicBookChapter(
    val id: String,
    val number: Int,
    val titleBn: String,
    val titleEn: String,
    val bodyBn: String,
    val bodyEn: String,
    val sourceBn: String,
    val sourceEn: String
) {
    fun title(lang: String): String = tr(lang, titleBn, titleEn)
    fun body(lang: String): String = tr(lang, bodyBn, bodyEn)
    fun source(lang: String): String = tr(lang, sourceBn, sourceEn)
}

data class IslamicBook(
    val id: String,
    val category: String,
    val titleBn: String,
    val titleEn: String,
    val authorBn: String,
    val authorEn: String,
    val descriptionBn: String,
    val descriptionEn: String,
    val chapters: List<IslamicBookChapter>
) {
    fun title(lang: String): String = tr(lang, titleBn, titleEn)
    fun author(lang: String): String = tr(lang, authorBn, authorEn)
    fun description(lang: String): String = tr(lang, descriptionBn, descriptionEn)
}

object IslamicBookLibraryRepository {
    @Volatile
    private var cached: List<IslamicBook>? = null

    fun loadBooks(context: Context): List<IslamicBook> {
        cached?.let { return it }
        return synchronized(this) {
            cached?.let { return it }
            val loaded = runCatching {
                val raw = context.assets.open("islamic_books_library.json")
                    .bufferedReader().use { it.readText() }
                parseJson(raw)
            }.getOrElse { emptyList() }
            cached = loaded
            loaded
        }
    }

    internal fun parseJson(raw: String): List<IslamicBook> {
        val root = JSONObject(raw)
        val arr = root.optJSONArray("books") ?: return emptyList()
        val out = ArrayList<IslamicBook>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val chArr = obj.optJSONArray("chapters") ?: continue
            val chapters = ArrayList<IslamicBookChapter>(chArr.length())
            for (j in 0 until chArr.length()) {
                val cObj = chArr.optJSONObject(j) ?: continue
                chapters.add(
                    IslamicBookChapter(
                        id = cObj.optString("id"),
                        number = cObj.optInt("number", j + 1),
                        titleBn = cObj.optString("titleBn"),
                        titleEn = cObj.optString("titleEn"),
                        bodyBn = cObj.optString("bodyBn"),
                        bodyEn = cObj.optString("bodyEn"),
                        sourceBn = cObj.optString("sourceBn"),
                        sourceEn = cObj.optString("sourceEn")
                    )
                )
            }
            out.add(
                IslamicBook(
                    id = obj.optString("id"),
                    category = obj.optString("category", "GENERAL"),
                    titleBn = obj.optString("titleBn"),
                    titleEn = obj.optString("titleEn"),
                    authorBn = obj.optString("authorBn"),
                    authorEn = obj.optString("authorEn"),
                    descriptionBn = obj.optString("descriptionBn"),
                    descriptionEn = obj.optString("descriptionEn"),
                    chapters = chapters.sortedBy { it.number }
                )
            )
        }
        return out
    }
}
