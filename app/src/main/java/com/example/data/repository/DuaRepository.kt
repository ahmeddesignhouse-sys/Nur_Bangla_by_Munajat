package com.example.data.repository

import android.content.Context
import com.example.data.model.DuaCategory
import com.example.data.model.DuaItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

class DuaRepository(private val context: Context) {

    @Volatile
    private var cachedDuas: List<DuaItem>? = null

    suspend fun loadAllDuas(): List<DuaItem> = withContext(Dispatchers.IO) {
        cachedDuas?.let { return@withContext it }
        val jsonText = context.assets.open("duas_catalog.json")
            .bufferedReader()
            .use { it.readText() }
        val array = JSONArray(jsonText)
        val result = ArrayList<DuaItem>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                DuaItem(
                    id = obj.getString("id"),
                    category = DuaCategory.fromKey(obj.getString("category")),
                    titleBn = obj.getString("titleBn"),
                    titleEn = obj.getString("titleEn"),
                    titleHi = obj.optString("titleHi", ""),
                    arabic = obj.getString("arabic"),
                    transliteration = obj.optString("transliteration", ""),
                    transliterationBn = obj.optString("transliterationBn", ""),
                    transliterationHi = obj.optString("transliterationHi", ""),
                    meaningBn = obj.getString("meaningBn"),
                    meaningEn = obj.getString("meaningEn"),
                    meaningHi = obj.optString("meaningHi", ""),
                    whenToReadBn = obj.optString("whenToReadBn", ""),
                    whenToReadEn = obj.optString("whenToReadEn", ""),
                    whenToReadHi = obj.optString("whenToReadHi", ""),
                    howToDoBn = obj.optString("howToDoBn", ""),
                    howToDoEn = obj.optString("howToDoEn", ""),
                    howToDoHi = obj.optString("howToDoHi", ""),
                    benefitBn = obj.optString("benefitBn", ""),
                    benefitEn = obj.optString("benefitEn", ""),
                    benefitHi = obj.optString("benefitHi", ""),
                    referenceBn = obj.optString("referenceBn", ""),
                    referenceEn = obj.optString("referenceEn", ""),
                    referenceHi = obj.optString("referenceHi", "")
                )
            )
        }
        cachedDuas = result
        result
    }

    fun filterDuas(
        allDuas: List<DuaItem>,
        query: String,
        selectedCategory: DuaCategory?,
        favoritesOnly: Boolean,
        favoriteIds: Set<String>
    ): List<DuaItem> {
        val trimmed = query.trim().lowercase()
        return allDuas.filter { dua ->
            val matchesFav = !favoritesOnly || favoriteIds.contains(dua.id)
            val matchesCategory = selectedCategory == null || dua.category == selectedCategory
            val matchesQuery = trimmed.isEmpty() ||
                dua.titleBn.lowercase().contains(trimmed) ||
                dua.titleEn.lowercase().contains(trimmed) ||
                dua.titleHi.lowercase().contains(trimmed) ||
                dua.meaningBn.lowercase().contains(trimmed) ||
                dua.meaningEn.lowercase().contains(trimmed) ||
                dua.meaningHi.lowercase().contains(trimmed) ||
                dua.whenToReadBn.lowercase().contains(trimmed) ||
                dua.whenToReadEn.lowercase().contains(trimmed) ||
                dua.whenToReadHi.lowercase().contains(trimmed) ||
                dua.howToDoBn.lowercase().contains(trimmed) ||
                dua.howToDoEn.lowercase().contains(trimmed) ||
                dua.howToDoHi.lowercase().contains(trimmed) ||
                dua.benefitBn.lowercase().contains(trimmed) ||
                dua.benefitEn.lowercase().contains(trimmed) ||
                dua.benefitHi.lowercase().contains(trimmed) ||
                dua.transliteration.lowercase().contains(trimmed) ||
                dua.transliterationBn.lowercase().contains(trimmed) ||
                dua.transliterationHi.lowercase().contains(trimmed) ||
                dua.referenceBn.lowercase().contains(trimmed) ||
                dua.referenceEn.lowercase().contains(trimmed) ||
                dua.referenceHi.lowercase().contains(trimmed) ||
                dua.arabic.contains(query.trim()) ||
                dua.category.titleBn.lowercase().contains(trimmed) ||
                dua.category.titleEn.lowercase().contains(trimmed) ||
                dua.category.titleHi.lowercase().contains(trimmed)
            matchesFav && matchesCategory && matchesQuery
        }
    }
}
